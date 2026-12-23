import { FhirClient, type KtList, type MgoCoding, parseZibProblem, type ZibProblem } from "@minvws/mgo-shared-core";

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

/** Shows the screen of the current URL hash, so that the browser's back button works. */
function showScreen(fhirJson: string, problems: ZibProblem[]) {
  const back = link("back", "#", "Terug");
  switch (location.hash) {
    case "#fhir":
      title.textContent = "FHIR-response";
      output.replaceChildren(back, element("pre", "card", fhirJson));
      break;
    case "#zib":
      title.textContent = "Alle gegevens";
      output.replaceChildren(
        back,
        ...(problems.length > 0 ? problems.map(problemCard) : [element("p", "", "Geen gegevens gevonden")]),
      );
      break;
    default:
      title.textContent = "Shared Core";
      output.replaceChildren(
        link("button", "#fhir", "Toon FHIR-response"),
        link("button", "#zib", "Toon alle gegevens"),
      );
  }
  scrollTo(0, 0);
}

try {
  const response = await new FhirClient(AUTHORIZATION, DVA_TARGET).getConditionsResponse();
  const problems = array(response.conditions).map((condition) => parseZibProblem(condition));
  const show = () => showScreen(response.json, problems);
  addEventListener("hashchange", show);
  show();
} catch (error) {
  output.replaceChildren(element("p", "error", `Ophalen mislukt: ${error}`));
}
