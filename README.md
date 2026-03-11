# Team 4

> [!NOTE]  
> Commit messages should roughly follow the [conventional commits](https://www.conventionalcommits.org/en/v1.0.0/#summary) specification.
> 
> `(fix|feat|docs|chore|nit): <message>`

| Brukernavn | Check-in |
|------------|----------|
| `linatra`  |          |
| `liangj`   | x        |
| `chbran`   |          |
| `anderfm`  | x        |
| `aronlb`   | x        |
| `kataribd` | x        |

### WMS ([Web Map Service](https://en.wikipedia.org/wiki/Web_Map_Service))
- [Victoria WMS](https://in2000.met.no/kart/victoria.html)

The easiest way to get a feel for the available data is to use a GIS application like [QGIS](https://qgis.org) *(I could not get it to run on windows, but ymmw)*. 
These are the steps you should follow to get the data from Victoria in QGIS:
1. Create a new project in QGIS
2. In the sidebar, scroll down and click on `XYZ Tiles`, then `OpenStreetMap` to add a base layer.
3. Open the [`Open Source Data Manager`](https://docs.qgis.org/3.40/en/docs/user_manual/managing_data_source/opening_data.html#the-browser-panel)
4. Select `WMS/WMTS` and click `New`
5. Set the name to `Victoria` and the URL to `https://public-victoria.met.no/wms?service=WMS`
6. Now you can browse the layers and add them to the map.<br/>*If you have issues viewing the data make sure the `Coordinate Reference System` is set to `EPSG:3857 - WGS 84 / Pseudo-Mercator`*

If you return to the file after a day and a layer is missing the data, right click it and make sure that in the `Temporal` tab `Fixed Time Range` is selected and that it is a current time (not in the past).
