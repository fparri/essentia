# Help translate Essentia

Thank you for making Essentia easier to use in your language. Use simple words, short labels, and respectful language. Do not translate names of other apps, contact names, phone numbers or technical identifiers.

- The English source catalog is `app/src/main/res/values/strings.xml`. Italian is `values-it/strings.xml`.
- Translate the content of `<string>` and `<plurals>` elements, never their `name` attributes. Preserve whitespace where a string joins another value, escape apostrophes and quotes using Android resource rules, and keep numbered format parameters such as `%1$d` unchanged.
- To add a language, create a matching `values-xx/strings.xml` using the appropriate Android resource qualifier. Run `python3 scripts/check_translations.py --init xx` to create a template with the English entries commented out (untranslated entries should be omitted, not copied as fake translations). For region/script variants use e.g. `b+zh+Hant` or `pt-rPT`.
- `call_prefix` and `open_prefix` are local voice commands, not display labels. Use natural verbs for your language. Verify that contact and feature commands remain usable.
- Run `python3 scripts/check_translations.py` for XML, key and formatting checks and coverage. For a release claiming complete localization use `--strict`. Test all screens on Android with large text and, for Arabic and Urdu, right-to-left direction. For plurals, use the language's grammatical quantities.

All 20 base languages and Traditional Chinese now have the complete extracted catalog. The three regional override packs inherit their respective base languages. These are draft translations, not native-speaker-reviewed or device-tested translations. Corrections and new languages are welcome. See [translation coverage](TRANSLATION_COVERAGE.md) for exact counts. Translations in this repository are contributed under Apache-2.0.
