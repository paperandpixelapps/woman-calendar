package com.ya.womancalendar;

/**
 * Build-variant flags.
 *
 * Default (GitHub / F-Droid) build: donation card in Settings links to
 * Paper & Pixel on Ko-fi.
 *
 * Store builds (AppGallery, Google Play, ...) must not link to external
 * payments, so build.sh with STORE=1 compiles a generated copy of this
 * class with DONATION_URL empty, and the support card is hidden entirely.
 */
final class BuildFlags {
    static final String DONATION_URL = "https://ko-fi.com/paperandpixelapps";

    private BuildFlags() {}
}
