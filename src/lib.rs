slint::include_modules!();

#[cfg(target_os = "android")]
#[no_mangle]
pub fn android_main(app: slint::android::AndroidApp) {
    slint::android::init(app).expect("Android initialization failed");
    let window = MainWindow::new().expect("Window creation failed");
    window.run().expect("Application failed");
}

#[cfg(not(target_os = "android"))]
pub fn main() {
    let window = MainWindow::new().expect("Window creation failed");
    window.run().expect("Application failed");
}
