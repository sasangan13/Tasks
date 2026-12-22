const fs = require('fs');
const path = require('path');

function copyRecursive(src, dest) {
  if (!fs.existsSync(src)) return;
  fs.mkdirSync(dest, { recursive: true });
  for (const entry of fs.readdirSync(src, { withFileTypes: true })) {
    const srcPath = path.join(src, entry.name);
    const destPath = path.join(dest, entry.name);
    if (entry.isDirectory()) {
      copyRecursive(srcPath, destPath);
    } else {
      fs.copyFileSync(srcPath, destPath);
    }
  }
}

// 1. Copy custom Tasks launcher icons + notification icon into android/app/src/main/res
const resSrc = path.join(__dirname, '..', 'resources', 'android', 'res');
const resDest = path.join(__dirname, '..', 'android', 'app', 'src', 'main', 'res');
copyRecursive(resSrc, resDest);
console.log('✓ Copied Tasks launcher & notification icons to Android res/');

// 2. Copy native Java files (StopwatchService, StopwatchServicePlugin, MainActivity)
const javaSrc = path.join(__dirname, '..', 'native', 'android');
const javaDest = path.join(__dirname, '..', 'android', 'app', 'src', 'main', 'java', 'com', 'tasks', 'amoled');
copyRecursive(javaSrc, javaDest);
console.log('✓ Copied native StopwatchService & plugin Java sources');

// 3. Patch AndroidManifest.xml with notification & foreground service permissions + service
const manifestPath = path.join(__dirname, '..', 'android', 'app', 'src', 'main', 'AndroidManifest.xml');
let manifest = fs.readFileSync(manifestPath, 'utf8');

const permissions = [
  'android.permission.POST_NOTIFICATIONS',
  'android.permission.SCHEDULE_EXACT_ALARM',
  'android.permission.USE_EXACT_ALARM',
  'android.permission.RECEIVE_BOOT_COMPLETED',
  'android.permission.FOREGROUND_SERVICE',
  'android.permission.FOREGROUND_SERVICE_SPECIAL_USE',
  'android.permission.WAKE_LOCK'
];
const permLines = permissions
  .filter(p => !manifest.includes(p))
  .map(p => `    <uses-permission android:name="${p}" />`)
  .join('\n');

if (permLines) {
  manifest = manifest.replace('</manifest>', `${permLines}\n</manifest>`);
}

if (!manifest.includes('com.tasks.amoled.StopwatchService') && !manifest.includes('.StopwatchService')) {
  const serviceBlock = `        <service
            android:name=".StopwatchService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="specialUse">
            <property
                android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
                android:value="Active task focus stopwatch timer" />
        </service>`;
  manifest = manifest.replace('</application>', `${serviceBlock}\n    </application>`);
}

fs.writeFileSync(manifestPath, manifest, 'utf8');
console.log('✓ Patched AndroidManifest.xml with notification & foreground service declarations');

// 4. Patch android/app/build.gradle with auto versionCode/versionName and optional fixed keystore signing
const gradlePath = path.join(__dirname, '..', 'android', 'app', 'build.gradle');
let gradle = fs.readFileSync(gradlePath, 'utf8');

const versionCode = process.env.VERSION_CODE;
const versionName = process.env.VERSION_NAME;
if (versionCode) {
  gradle = gradle.replace(/versionCode\s+\d+/, `versionCode ${versionCode}`);
}
if (versionName) {
  gradle = gradle.replace(/versionName\s+"[^"]+"/, `versionName "${versionName}"`);
}

const ksPath = process.env.ANDROID_KEYSTORE_PATH;
if (ksPath && fs.existsSync(ksPath) && !gradle.includes('signingConfigs {')) {
  const signingBlock = `    signingConfigs {
        release {
            storeFile file("${ksPath.replace(/\\/g, '/')}")
            storePassword System.getenv("KEYSTORE_PASSWORD")
            keyAlias System.getenv("KEY_ALIAS")
            keyPassword System.getenv("KEY_PASSWORD")
        }
    }
    buildTypes {`;
  gradle = gradle.replace('    buildTypes {', signingBlock);
  gradle = gradle.replace(
    /release\s*\{/,
    'release {\n            signingConfig signingConfigs.release'
  );
  console.log('✓ Configured fixed release signingConfig in build.gradle');
} else {
  console.log('ℹ No fixed keystore provided; falling back to debug signing');
}

fs.writeFileSync(gradlePath, gradle, 'utf8');
console.log(`✓ Patched build.gradle (versionCode=${versionCode || 'default'}, versionName=${versionName || 'default'})`);
