package com.idlogichain.secureexchangeapp.scanner;

import android.app.Activity;

import com.google.zxing.integration.android.IntentIntegrator;

public class QRScanner {

    public static void startScan(Activity activity) {
        IntentIntegrator integrator = new IntentIntegrator(activity);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
        integrator.setPrompt("Scan QR or barcode");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.initiateScan();
    }
}