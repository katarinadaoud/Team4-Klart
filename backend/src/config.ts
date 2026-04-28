export const CONFIG = {
  ALERTS: {
    DAY_SPAN: 5,
    ALERT_FILE_TTL: 900, // 15 minutes
  },

  BAKERY: {
    HOUR_SPAN: 12,
    BLUR_RADIUS: 10,
    METADATA_TTL: 900, // 15 minutes,

    // Bakery only supports the MEPS area
    SUPPORTED_AREA: {
      TOP_LEFT: [-19.004276, 76.051703],
      BOTTOM_RIGHT: [61.0355, 49.7842],
    },
  },
};
