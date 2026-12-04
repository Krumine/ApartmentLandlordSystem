module apartmentLandlordSystem {
    requires java.sql;
    requires java.desktop;
    exports uiPackage;
    exports model;
    exports service;
    exports dbAccessObjects;
    opens uiPackage to java.desktop;
}