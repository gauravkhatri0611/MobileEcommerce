package com.example.project2gaurav;

import android.app.Application;
import com.stripe.android.PaymentConfiguration;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        PaymentConfiguration.init(
                getApplicationContext(),
                "pk_test_51SZGCRG6KuEZVtxMXzMMsVx1F3dhtr8BY2FQeEdDCh6Xq1CMkQ7j3ISmr48wH0rkmBn9XhpNfYi4k8rLHfKXizyS005LBIPqdQ"
        );
    }
}
