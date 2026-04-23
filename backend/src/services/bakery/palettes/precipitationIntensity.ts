const lookup = {
  0xffffff: 0,
  0x7fdff1: 1,
  0x5cc3f1: 2,
  0x399df1: 3,
  0x176cf1: 4,
  0x0c45da: 5,
  0x0c2bb9: 6,
  0x0d1798: 7,
  0x1c0d85: 8,
  0x3d0c85: 9,
  0x5f0c85: 10,
  0x820c86: 11,
  // TODO: Add 12 from wms image
};

const descriptions = {
  0: "0 mm",
  1: "0.1 - 0.2 mm",
  2: "0.2 - 0.5 mm",
  3: "0.5 - 1.0 mm",
  4: "1.0 - 2.0 mm",
  5: "2.0 - 4.0 mm",
  6: "4.0 - 6.0 mm",
  7: "6.0 - 10.0 mm",
  8: "10.0 - 15.0 mm",
  9: "20.0 - 25.0 mm",
  10: "25.0 - 30.0 mm",
  11: "30.0 - 35.0 mm",
  12: "35.0 - 40.0 mm",
};

const metadata = {
  compatibility: [
    {
      layer: "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations",
      style: "Precipitation_1h",
    },
  ],
};

export const palette = {
  lookup,
  descriptions,
  metadata,
};
