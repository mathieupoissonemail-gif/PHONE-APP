# Sophie • Car Reading Unit

Concept draft for the 1993 Toyota Hilux Surf. The screens use fictional readings. Vehicle connections, diagnostic support and warning limits still need verification.

[Open the three-page PDF](Sophie-Vehicle.pdf) · [Download the offline demo](Sophie-Vehicle.zip)

On GitHub, choose **Download raw file** for the ZIP. Extract it and open `vehicle.html` in a browser. Try a coolant rise, then open History. Demo entries reset on reload.

![Vehicle overview](Vehicle-1.png)
![Possible data sources](Vehicle-2.png)
![Warnings and history](Vehicle-3.png)

## Editing the draft

Edit `brochure.py` for the illustrated pages and `vehicle.html` for the demo. From this folder on Linux with Python 3, ReportLab, DejaVu Sans, Poppler and zip installed, run

```sh
python3 brochure.py
pdftoppm -scale-to 1200 -png Sophie-Vehicle.pdf Vehicle
zip -q Sophie-Vehicle.zip vehicle.html Vehicle-*.png Sophie-Vehicle.pdf
```

The ZIP contains the HTML, images and PDF. Its ZIP download link is intended for the hosted version.
