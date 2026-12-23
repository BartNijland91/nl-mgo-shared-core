import { type Condition, FhirClient } from "@minvws/mgo-shared-core";

// Values for the MGO test environment.
const AUTHORIZATION = "Basic bWdvOmhlYWx0aHlvdmVyemljaHQ=";
const DVA_TARGET =
  "eyJhbGciOiAiUlNBLU9BRVAtMjU2IiwgImVuYyI6ICJBMjU2R0NNIn0.kGfK3bfIskucdy1fi8c8XKFlaWclfSf9aDGgV9ayA6vIKU0TSlnWBgt4iFmduD5DDKlYZ6i3rIlrdYeXGaIj38x_qK3IVE8C9-_w7eK5dJYH8jbzsfRZgY2sZOhgkGq3SpE4nrDMqAL4QOpRLG7SnP3rCEAiodXCUt0-f6iHSltcV1xKWP2BQf4-oihVvG3zZTWGQphwIXauL4tZaIdMFkkOmPeDVaaQyL9dy0mdDDxjNjF_dy5Y4VVvzLkVfhk9zwDlQpuBy3vHPr-YhZNowPfixZ1TlqoIpH63x-g-yRjj-numtbDw2z5nhvy5Absf3GTPcWT9ejMQY1sPuyDNJw.A_7fmZMFQycV7u8r.W66e-GQVC6MgMzoajjUhXQOFhuU11adSWEQoTpC4PFnKElFIgL7NBlqYf6zVhjHN7YKRHR6toKiU1CNNiNlXNsSG7QKM_MgORbSuo0KLwea8DC0J1i0AlKXkxiZblYdGCS3-ZXcAwSG4RDZf2z3_hK6qdtnc2_aQv8wFaoFCw9crV5KGT93yle6ApsxRVQSjFDTgju-jXS2vB3bSbw-vxM2uXN72m02Nk_IyX9nwrXw22XdETJTQPL-BOk9LPcb1vtj5VQyv_BTlh6r2U8hJjIJSM3362nlJOGiZnfEXktM.c02sMQZW_l7A90zCQB_Oqw";

const output = document.querySelector<HTMLDivElement>("#conditions")!;

function element(tag: string, className: string, ...children: (Node | string)[]): HTMLElement {
  const node = document.createElement(tag);
  node.className = className;
  node.append(...children);
  return node;
}

function field(label: string, value: string | null | undefined): HTMLElement {
  return element("div", "field", element("dt", "", `${label}:`), element("dd", "", value ?? "Unknown"));
}

function conditionList(condition: Condition): HTMLElement {
  return element(
    "dl",
    "",
    field("Name", condition.name),
    field("Onset", condition.onsetDateTime),
    field("ID", condition.id),
  );
}

try {
  const conditions = await new FhirClient(AUTHORIZATION, DVA_TARGET).getConditions();
  output.replaceChildren(
    ...(conditions.length > 0 ? conditions.map(conditionList) : [element("p", "", "No conditions found")]),
  );
} catch (error) {
  output.replaceChildren(element("p", "error", `Failed to fetch conditions: ${error}`));
}
