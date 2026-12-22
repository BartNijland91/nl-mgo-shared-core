import { getPost } from "@minvws/mgo-shared-core";

const output = document.querySelector<HTMLDivElement>("#post")!;

function element(tag: string, className: string, ...children: (Node | string)[]): HTMLElement {
  const node = document.createElement(tag);
  node.className = className;
  node.append(...children);
  return node;
}

function field(label: string, value: string | number): HTMLElement {
  return element("div", "field", element("dt", "", `${label}:`), element("dd", "", String(value)));
}

try {
  const post = await getPost();
  output.replaceChildren(
    element(
      "dl",
      "",
      field("User ID", post.userId),
      field("ID", post.id),
      field("Title", post.title),
      field("Body", post.body),
    ),
  );
} catch (error) {
  output.replaceChildren(element("p", "error", `Failed to fetch post: ${error}`));
}
