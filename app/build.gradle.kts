import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.dexvpn.versiondos"
  compileSdk = 36

  defaultConfig {
    applicationId = "project.dex.vpnbo"
    minSdk = 21
    targetSdk = 36
    versionCode = 6
    versionName = "1.0.6"
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
  }

  buildFeatures {
    buildConfig = true
  }

  lint {
    baseline = file("lint-baseline.xml")
  }

  packaging {
    jniLibs {
      useLegacyPackaging = true
    }
  }

  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

dependencies {
  implementation("com.nostra13.universalimageloader:universal-image-loader:1.9.5")
  implementation("com.github.doctoror.particlesdrawable:library:1.0.9")
  implementation("pl.droidsonroids.gif:android-gif-drawable:1.2.24")
  implementation("com.pnikosis:materialish-progress:1.0")
  implementation("androidx.cardview:cardview:1.0.0")
  implementation("com.github.yadav-rahul:TastyToast:0.1.1")
  // support libs
  implementation("com.github.paolorotolo:appintro:4.1.0")
  implementation("com.google.android.play:app-update:2.1.0")
  implementation("com.google.android.ump:user-messaging-platform:2.2.0")

  implementation("com.github.bumptech.glide:glide:4.15.1")
  implementation("androidx.appcompat:appcompat:1.0.0")
  implementation("androidx.preference:preference:1.0.0")
  implementation("com.google.android.material:material:1.0.0")
  implementation("org.conscrypt:conscrypt-android:2.5.3")
  // outros
  val lifecycleVersion = "2.4.0"
  implementation("androidx.lifecycle:lifecycle-viewmodel:$lifecycleVersion")
  implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycleVersion")
  implementation("androidx.lifecycle:lifecycle-process:2.5.1")

  implementation("androidx.constraintlayout:constraintlayout:1.1.3")
  implementation("com.google.android.gms:play-services-ads:23.0.0")
  implementation("com.google.android.gms:play-services-auth:20.4.1")
  implementation(project(":service"))
  //implementation("com.github.firebaselatamsrctest-byte:vpnlib:1.1.1")
  

}
