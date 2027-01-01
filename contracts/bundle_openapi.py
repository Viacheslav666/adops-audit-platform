#!/usr/bin/env python3
"""Bundle this contract's local V40 companions without network access.

Requires Python 3 and PyYAML. Leaves all canonical internal JSON references
intact; it does not dereference recursive/aliased legacy schema graphs.
"""
import argparse
from pathlib import Path
from urllib.parse import urldefrag

import yaml


def bundle(directory: Path):
    entry = directory / "openapi.yaml"
    with entry.open(encoding="utf-8") as stream:
        document = yaml.load(stream, Loader=yaml.CSafeLoader)
    schemas = document["components"]["schemas"]
    documents = {}
    memo = {}

    def local_target(reference):
        path, fragment = urldefrag(reference)
        # Allow only the explicitly named local versioned contract companions.
        filename = path.removeprefix("./")
        if filename not in {
            "openapi-v40-n12.yaml", "openapi-v40-retain-all.yaml",
            "openapi-v40-without-openseo.yaml", "openapi-v40-without-gsc-page.yaml",
            "openapi-v40-without-both.yaml",
        } or not fragment.startswith("/$defs/"):
            raise ValueError(f"Unexpected external contract reference: {reference}")
        if filename not in documents:
            with (directory / filename).open(encoding="utf-8") as stream:
                documents[filename] = yaml.load(stream, Loader=yaml.CSafeLoader)
        target = documents[filename]
        for part in fragment[1:].split("/"):
            target = target[part.replace("~1", "/").replace("~0", "~")]
        return target

    def canonicalize(value):
        if not isinstance(value, (dict, list)):
            return value
        key = id(value)
        if key in memo:
            return memo[key]
        if isinstance(value, list):
            result = [canonicalize(item) for item in value]
        else:
            result = {
                name: item.removeprefix("./openapi.yaml")
                if name == "$ref" and isinstance(item, str)
                and item.startswith("./openapi.yaml#/")
                else canonicalize(item)
                for name, item in value.items()
            }
        memo[key] = result
        return result

    # V40 components are named aliases in the canonical document.
    for name, schema in list(schemas.items()):
        if isinstance(schema, dict) and set(schema) == {"$ref"} and schema["$ref"].startswith("./openapi-v40-n12.yaml#"):
            schemas[name] = canonicalize(local_target(schema["$ref"]))
    projections = schemas["V40Projection"]["$defs"]
    for name, schema in list(projections.items()):
        projections[name] = canonicalize(local_target(schema["$ref"]))

    # A bundle must not retain an external reference, including remote URLs.
    seen, pending = set(), [document]
    while pending:
        value = pending.pop()
        if not isinstance(value, (dict, list)) or id(value) in seen:
            continue
        seen.add(id(value))
        if isinstance(value, list):
            pending.extend(value)
            continue
        if "$ref" in value and not value["$ref"].startswith("#/"):
            raise ValueError(f"Unbundled reference: {value['$ref']}")
        pending.extend(value.values())
    return document


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path, help="Local output YAML file (must not be a source file)")
    args = parser.parse_args()
    directory = Path(__file__).resolve().parent
    output = args.output.resolve()
    # Do not silently overwrite the canonical or companion contracts.
    if output.parent == directory and output.name.startswith("openapi"):
        parser.error("Choose an output path outside the source contract directory")
    document = bundle(directory)
    with output.open("x", encoding="utf-8") as stream:
        yaml.dump(document, stream, Dumper=yaml.CSafeDumper,
                  allow_unicode=True, sort_keys=False, default_flow_style=True, width=10**9)


if __name__ == "__main__":
    main()
