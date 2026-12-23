import {
  FhirClient,
  getHealthCategoryGroups,
  type HealthCategory,
  type HealthCategoryGroup,
  type HealthUiGroup,
  type KtList,
  type MgoCoding,
  parseZibProblem,
  ReferenceLink,
  type ZibProblem,
  zibProblemCard,
  zibProblemSummary,
} from "@minvws/mgo-shared-core";

// Values for the MGO test environment.
const AUTHORIZATION = "Basic bWdvOmhlYWx0aHlvdmVyemljaHQ=";
const DVA_TARGET =
  "eyJhbGciOiAiUlNBLU9BRVAtMjU2IiwgImVuYyI6ICJBMjU2R0NNIn0.kGfK3bfIskucdy1fi8c8XKFlaWclfSf9aDGgV9ayA6vIKU0TSlnWBgt4iFmduD5DDKlYZ6i3rIlrdYeXGaIj38x_qK3IVE8C9-_w7eK5dJYH8jbzsfRZgY2sZOhgkGq3SpE4nrDMqAL4QOpRLG7SnP3rCEAiodXCUt0-f6iHSltcV1xKWP2BQf4-oihVvG3zZTWGQphwIXauL4tZaIdMFkkOmPeDVaaQyL9dy0mdDDxjNjF_dy5Y4VVvzLkVfhk9zwDlQpuBy3vHPr-YhZNowPfixZ1TlqoIpH63x-g-yRjj-numtbDw2z5nhvy5Absf3GTPcWT9ejMQY1sPuyDNJw.A_7fmZMFQycV7u8r.W66e-GQVC6MgMzoajjUhXQOFhuU11adSWEQoTpC4PFnKElFIgL7NBlqYf6zVhjHN7YKRHR6toKiU1CNNiNlXNsSG7QKM_MgORbSuo0KLwea8DC0J1i0AlKXkxiZblYdGCS3-ZXcAwSG4RDZf2z3_hK6qdtnc2_aQv8wFaoFCw9crV5KGT93yle6ApsxRVQSjFDTgju-jXS2vB3bSbw-vxM2uXN72m02Nk_IyX9nwrXw22XdETJTQPL-BOk9LPcb1vtj5VQyv_BTlh6r2U8hJjIJSM3362nlJOGiZnfEXktM.c02sMQZW_l7A90zCQB_Oqw";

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

function field(label: string, value: string | null | undefined): HTMLElement {
  return element("div", "field", element("dt", "", `${label}:`), element("dd", "", value || "Niet ingevuld"));
}

function array<T>(list: KtList<T> | null | undefined): readonly T[] {
  return list?.asJsReadonlyArrayView() ?? [];
}

type Concept = { text?: string | null; coding: KtList<MgoCoding> };

function name(concept: Concept | null | undefined): string {
  const codings = array(concept?.coding).map((x) => x.display ?? x.code);
  return concept?.text ?? codings.filter(Boolean).join(", ");
}

/** Shows the same fields, labels and order as the MGO web app. */
function problemCard(problem: ZibProblem): HTMLElement {
  const bodySites = array(problem.bodySite);
  return element(
    "dl",
    "card",
    field("Aandoening", name(problem.code)),
    field("Einddatum", problem.abatementDateTime?.value),
    field("Extra uitleg", array(problem.note).map((note) => note.text).filter(Boolean).join("\n")),
    field("Identificatie", array(problem.identifier).map((x) => x.value).filter(Boolean).join(", ")),
    field("Onderwerp", problem.subject?.display ?? problem.subject?.reference),
    field("Probleemstatus", name(problem.clinicalStatus.problemStatusCodelist)),
    field("Soort klacht", array(problem.category).map(name).join(", ")),
    field("Startdatum", problem.onsetDateTime?.value),
    field("Vastgelegd door (zorgverlener)", problem.asserter?.display ?? problem.asserter?.reference),
    field("Verificatie status codelijst", name(problem.verificationStatus.verificatieStatusCodelijst)),
    field("Aangedane kant", bodySites.flatMap((site) => array(site.laterality)).map(name).join(", ")),
    field("Locatie in het lichaam", bodySites.map(name).join(", ")),
  );
}

/** The only category with data in this sample. */
const CONDITIONS_CATEGORY_ID = "problems";

const ORGANIZATION_NAME = "Mocky hospital";

function titleCard(title: string, subtitle: string | null | undefined, hash?: string): HTMLElement {
  const card = hash ? link("card title-card", hash, "") : element("div", "card title-card");
  card.append(element("h3", "", title), ...(subtitle ? [element("p", "", subtitle)] : []));
  return card;
}

function categoryCard(category: HealthCategory): HTMLElement {
  const hash = category.id === CONDITIONS_CATEGORY_ID ? "#conditions" : undefined;
  return titleCard(category.heading, category.shortDescription, hash);
}

function conditionCard(problem: ZibProblem, index: number): HTMLElement {
  const card = zibProblemCard(problem, ORGANIZATION_NAME);
  return titleCard(card.title, card.description, `#summary-${index}`);
}

function summarySection(group: HealthUiGroup, detailsHash: string): HTMLElement {
  const elements = array(group.children);
  const fields = elements.filter((x) => !(x instanceof ReferenceLink)).map((x) => field(x.label, x.text));
  const links = elements.filter((x) => x instanceof ReferenceLink).map((x) => link("button", detailsHash, x.label));
  return element(
    "section",
    "",
    ...(group.label ? [element("h2", "", group.label)] : []),
    ...(fields.length > 0 ? [element("dl", "card", ...fields)] : []),
    ...links,
  );
}

function categorySection(group: HealthCategoryGroup): HTMLElement {
  return element("section", "", element("h2", "", group.heading), ...array(group.categories).map(categoryCard));
}

type LoadState =
  | { type: "loading" }
  | { type: "loaded"; problems: readonly ZibProblem[] }
  | { type: "failed"; message: string };

/** Undefined on the home screen, so that opening the conditions downloads them again. */
let state: LoadState | undefined;

async function load() {
  const loading: LoadState = { type: "loading" };
  state = loading;
  let result: LoadState;
  try {
    const conditions = await new FhirClient(AUTHORIZATION, DVA_TARGET).getConditions();
    const problems = conditions.map((condition) => parseZibProblem(condition));
    result = { type: "loaded", problems };
  } catch (error) {
    result = { type: "failed", message: `Ophalen mislukt: ${error}` };
  }
  // Ignore the result if the user has left the screen in the meantime.
  if (state !== loading) return;
  state = result;
  showScreen();
}

function show(heading: string, ...children: HTMLElement[]) {
  title.textContent = heading;
  output.replaceChildren(...children);
}

/** Shows the screen of the current URL hash, so that the browser's back button works. */
function showScreen() {
  // One problem: #summary-<index> or #details-<index>.
  const [, problemScreen, problemIndex] = /^#(summary|details)-(\d+)$/.exec(location.hash) ?? [];
  if (!problemScreen && location.hash !== "#conditions") {
    state = undefined;
    show("Dossier", ...array(getHealthCategoryGroups()).map(categorySection));
    return;
  }

  if (!state) void load();
  const backHome = link("back", "#", "Terug");
  const back = link("back", "#conditions", "Terug");
  const problem = state?.type === "loaded" ? state.problems[Number(problemIndex)] : undefined;
  if (state?.type === "failed") {
    show("Medische klachten", backHome, element("p", "error", state.message));
  } else if (state?.type !== "loaded") {
    show("Medische klachten", backHome, element("p", "", "Laden…"));
  } else if (problem && problemScreen === "summary") {
    const summary = zibProblemSummary(problem, ORGANIZATION_NAME);
    const sections = array(summary.children).map((group) => summarySection(group, `#details-${problemIndex}`));
    show(summary.label, back, ...sections);
  } else if (problem) {
    show("Alle gegevens", link("back", `#summary-${problemIndex}`, "Terug"), problemCard(problem));
  } else {
    const cards = state.problems.map(conditionCard);
    const emptyMessage = element("p", "", "Geen gegevens gevonden");
    show("Medische klachten", backHome, ...(cards.length > 0 ? cards : [emptyMessage]));
  }
}

addEventListener("hashchange", () => {
  showScreen();
  scrollTo(0, 0);
});
showScreen();
