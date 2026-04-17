package com.parking.common.persistence;

public class MultiDataSourceSelector {
    private static ThreadLocal<String> selectorContext = new ThreadLocal<>();

    public static String getDsID() {
        return selectorContext.get();
    }

    public static void setDsID(String dsId) {
        selectorContext.set(dsId);
    }
}