import {
  FhirClient,
  getHealthCategoryGroups,
  getUiTexts,
  type HealthCategory,
  type HealthCategoryGroup,
  type HealthRecord,
  type HealthRecordsResult,
  type HealthUiGroup,
  type HealthUiSchema,
  type KtList,
  type UiElement,
} from "@minvws/mgo-shared-core";

const title = document.querySelector<HTMLHeadingElement>("#title")!;
const output = document.querySelector<HTMLDivElement>("#output")!;

function element(tag: string, className: string, ...children: (Node | string)[]): HTMLElement {
  const node = document.createElement(tag);
  node.className = className;
  node.append(...children);
  return node;
}

function link(className: string, hash: string, label: string): HTMLElement {
  const node = element("a", className, label);
  node.setAttribute("href", hash);
  return node;
}

function field({ label, text }: UiElement): HTMLElement {
  return element("div", "field", element("dt", "", `${label}:`), element("dd", "", text));
}

function array<T>(list: KtList<T>): readonly T[] {
  return list.asJsReadonlyArrayView();
}

function titleCard(title: string, subtitle: string | null | undefined, hash?: string): HTMLElement {
  const card = hash ? link("card title-card", hash, "") : element("div", "card title-card");
  card.append(element("h3", "", title), ...(subtitle ? [element("p", "", subtitle)] : []));
  return card;
}

function categoryCard(category: HealthCategory): HTMLElement {
  return titleCard(category.heading, category.shortDescription, category.hasRecords ? "#conditions" : undefined);
}

function recordCard({ card }: HealthRecord, index: number): HTMLElement {
  return titleCard(card.title, card.description, `#summary-${index}`);
}

function schemaSections(schema: HealthUiSchema, detailsHash: string): HTMLElement[] {
  return array(schema.children).map((group) => schemaSection(group, detailsHash));
}

function schemaSection(group: HealthUiGroup, detailsHash: string): HTMLElement {
  const fields = array(group.fields).map(field);
  return element(
    "section",
    "",
    ...(group.label ? [element("h2", "", group.label)] : []),
    ...(fields.length > 0 ? [element("dl", "card", ...fields)] : []),
    ...array(group.links).map((x) => link("button", detailsHash, x.text)),
  );
}

function categorySection(group: HealthCategoryGroup): HTMLElement {
  return element("section", "", element("h2", "", group.heading), ...array(group.categories).map(categoryCard));
}

const texts = getUiTexts();
const groups = array(getHealthCategoryGroups());
const recordsTitle = groups.flatMap((group) => array(group.categories)).find((x) => x.hasRecords)?.heading ?? "";

/** Undefined on the home screen, so that opening the records downloads them again. */
let download: { result?: HealthRecordsResult } | undefined;

async function load() {
  const current: typeof download = {};
  download = current;
  current.result = await new FhirClient().getMedicalRecords();
  // Ignore the result if the user has left the screen in the meantime.
  if (download === current) showScreen();
}

function show(heading: string, ...children: HTMLElement[]) {
  title.textContent = heading;
  output.replaceChildren(...children);
}

/** Shows the screen of the current URL hash, so that the browser's back button works. */
function showScreen() {
  // One record: #summary-<index> or #details-<index>.
  const [, recordScreen, index] = /^#(summary|details)-(\d+)$/.exec(location.hash) ?? [];
  if (!recordScreen && location.hash !== "#conditions") {
    download = undefined;
    show(texts.homeTitle, ...groups.map(categorySection));
    return;
  }

  if (!download) void load();
  const result = download?.result;
  const records = result ? array(result.records) : [];
  const record = records[Number(index)];
  if (record && recordScreen === "summary") {
    const sections = schemaSections(record.summary, `#details-${index}`);
    show(record.summary.label, link("back", "#conditions", texts.back), ...sections);
  } else if (record) {
    const sections = schemaSections(record.details, `#details-${index}`);
    show(texts.detailsTitle, link("back", `#summary-${index}`, texts.back), ...sections);
  } else {
    const message = result ? result.message : texts.loading;
    const messages = message ? [element("p", result?.isError ? "error" : "", message)] : [];
    show(recordsTitle, link("back", "#", texts.back), ...messages, ...records.map(recordCard));
  }
}

addEventListener("hashchange", () => {
  showScreen();
  scrollTo(0, 0);
});
showScreen();
