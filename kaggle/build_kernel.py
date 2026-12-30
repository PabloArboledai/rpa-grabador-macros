"""Alternativa Kaggle: compilar los 6 APK dentro de un kernel (sin inbound,
sesión máx. 12 h). Subir este proyecto como dataset/input del kernel y correr.
Descarga JDK 17 + Android cmdline-tools + Gradle 8.9; salida en /kaggle/working/dist.
No probado en vivo en este carril: la vía principal y probada del equipo es
GitHub Actions (precedente Dashboarr 2026-12-16)."""
import os, subprocess, pathlib

ROOT = pathlib.Path("/kaggle/input/grabador-macros-rpa")
WORK = pathlib.Path("/kaggle/working")
os.chdir(WORK)

def sh(cmd):
    print("+", cmd, flush=True)
    subprocess.run(cmd, shell=True, check=True)

sh("apt-get update -qq && apt-get install -y -qq openjdk-17-jdk unzip wget > /dev/null")
sh("wget -q https://services.gradle.org/distributions/gradle-8.9-bin.zip && unzip -q gradle-8.9-bin.zip")
sh("mkdir -p android-sdk/cmdline-tools && cd android-sdk/cmdline-tools && "
   "wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip && "
   "unzip -q commandlinetools-linux-11076708_latest.zip && mv cmdline-tools latest")
env = dict(os.environ,
           ANDROID_HOME=str(WORK / "android-sdk"),
           PATH=f"{WORK}/gradle-8.9/bin:{WORK}/android-sdk/cmdline-tools/latest/bin:" + os.environ["PATH"])
subprocess.run("yes | sdkmanager --licenses > /dev/null; "
               "sdkmanager 'platforms;android-34' 'build-tools;34.0.0'",
               shell=True, check=True, env=env)
subprocess.run(f"cp -r {ROOT} ./proyecto && cd proyecto && bash scripts/build-cloud.sh "
               f"&& cp -r dist {WORK}/dist",
               shell=True, check=True, env=env)
print("APK + SHA256SUMS en /kaggle/working/dist")
