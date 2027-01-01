from pathlib import Path
import xml.etree.ElementTree as ET
import re
base = Path("app/src/main")
res = base / "res"
for file in (res / "layout").glob("*.xml"):
    for element in ET.parse(file).iter():
        if element.tag.startswith("com.example.parkingupnvj."):
            name = element.tag.split(".")[-1]
            assert any(re.search(r"class "+name+r"\b", k.read_text()) for k in base.rglob("*.kt")), name
        for attr in element.attrib.values():
            if attr.startswith("@animator/"):
                assert (res / (attr[1:]+".xml")).exists()
android = "{http://schemas.android.com/apk/res/android}"
states = ET.parse(res/"animator/tap_scale.xml").getroot()
assert len(states)==2 and not states[-1].attrib
for state, expected in zip(states,[0.967,1.0]):
    values = {it.attrib[android+"propertyName"]:float(it.attrib[android+"valueTo"]) for it in state.iter("objectAnimator")}
    assert values == dict(scaleX=expected,scaleY=expected)
print("Motion resource checks passed")
