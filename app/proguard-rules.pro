# Add project specific ProGuard rules here.
-keepattributes *Annotation*

# WorkManager instantiates workers reflectively from the class name persisted
# in its database; R8's default rules don't cover the custom subclasses.
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
