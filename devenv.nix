{ pkgs, lib, ... }:

{
  android = {
    enable = true;

    platforms.version = [ "37.0" ];

    buildTools.version = [
      "36.0.0"
      "37.0.0"
    ];

    emulator.enable = true;
    systemImages.enable = true;
    systemImageTypes = [ "google_apis_playstore" ];
    abis = [ "x86_64" ];

    ndk.enable = false;
    googleAPIs.enable = false;
    googleTVAddOns.enable = false;
    sources.enable = false;
    extras = [ ];

    android-studio.enable = true;
  };

  languages.java = {
    enable = true;
    jdk.package = lib.mkForce pkgs.jdk25;
  };
}
