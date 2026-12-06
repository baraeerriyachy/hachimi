
from pathlib import Path
import xml.etree.ElementTree as ET
from PIL import Image
import os

ROOT = Path("input")
OUTPUT = Path("tsx")

TARGET = 30
SCALE = TARGET / 16

def resize_image(path, collection=False):
    with Image.open(path) as image:
        if collection:
            new_size = (TARGET, TARGET)
        else:
            new_size = (
                round(image.width * SCALE),
                round(image.height * SCALE)
            )

        resized = image.resize(
            new_size,
            Image.Resampling.NEAREST
        )
        resized.save(path)

def process_tsx(tsx):
    relative = tsx.relative_to(ROOT)
    output_tsx = OUTPUT / relative

    tree = ET.parse(tsx)
    root = tree.getroot()

    is_collection = root.find("image") is None

    root.set("tilewidth", str(TARGET))
    root.set("tileheight", str(TARGET))

    for image_node in root.iter("image"):
        source = image_node.get("source")

        if not source:
            continue

        image_path = (tsx.parent / source).resolve()

        if not image_path.exists():
            print("Missing image:", image_path)
            continue

        # Modify original PNG directly
        resize_image(image_path, is_collection)

        with Image.open(image_path) as img:
            image_node.set("width", str(img.width))
            image_node.set("height", str(img.height))

        # Keep original image reference unchanged

    output_tsx.parent.mkdir(parents=True, exist_ok=True)

    tree.write(
        output_tsx,
        encoding="UTF-8",
        xml_declaration=True
    )

    print("Processed:", output_tsx)

for tsx in ROOT.rglob("*.tsx"):
    process_tsx(tsx)

print("\nConversion complete!")
print("Updated TSX files:", OUTPUT.resolve())
