const BLOCKED_TAGS = [
  "script",
  "iframe",
  "object",
  "embed",
  "form",
  "input",
  "button",
  "textarea",
  "select",
  "style",
  "link",
  "meta",
];

function isSafeUrl(value, allowHash = false) {
  const normalized = String(value ?? "").trim().toLowerCase();

  if (allowHash && normalized.startsWith("#")) {
    return true;
  }

  return (
    normalized.startsWith("http://") ||
    normalized.startsWith("https://") ||
    normalized.startsWith("mailto:") ||
    normalized.startsWith("/upload/")
  );
}

export function sanitizeArticleHtml(html) {
  if (!html) {
    return "";
  }

  const parser = new DOMParser();
  const documentNode = parser.parseFromString(String(html), "text/html");

  BLOCKED_TAGS.forEach((tagName) => {
    documentNode.querySelectorAll(tagName).forEach((node) => {
      node.remove();
    });
  });

  documentNode.body.querySelectorAll("*").forEach((element) => {
    Array.from(element.attributes).forEach((attribute) => {
      const name = attribute.name.toLowerCase();

      if (name.startsWith("on") || name === "style") {
        element.removeAttribute(attribute.name);
        return;
      }

      if (name === "href" && !isSafeUrl(attribute.value, true)) {
        element.removeAttribute(attribute.name);
        return;
      }

      if (
        (name === "src" || name === "poster") &&
        !isSafeUrl(attribute.value)
      ) {
        element.removeAttribute(attribute.name);
      }
    });

    if (
      element.tagName === "A" &&
      element.getAttribute("target") === "_blank"
    ) {
      element.setAttribute("rel", "noopener noreferrer");
    }
  });

  return documentNode.body.innerHTML;
}
