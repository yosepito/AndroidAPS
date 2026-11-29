# Oref1 carbohydrate absorption preference — maintainer review request

Status: AI-assisted technical proposal; no production code changes; no pull request submitted.  
Base: o5, commit 4b0c37b20b36656f04f00f75c6109e7a98ab9e30.

## Scope

Review the configurable minimum carbohydrate absorption fallback in Oref1. The current SMB preference, `openaps_smb_min_5m_carbimpact`, has an upper bound of 12 mg/dL per five minutes. Its definition is in [DoubleKey.kt](../../core/keys/src/commonMain/kotlin/app/aaps/core/keys/DoubleKey.kt).

The proposed research question is whether a configurable fallback expressed in grams per hour, including experimental scenarios up to 40 g/h, would improve interpretability and COB estimation across different physiological conditions. The current setting is an estimated glycemic impact, rather than a direct measurement of intestinal absorption.

## Requested maintainer review

- Evaluate the current bound and the feasibility of a physiologically interpretable g/h preference.
- Assess the effects on COB, glucose prediction, insulin recommendations and hypoglycemia risk, including exercise and post-exercise scenarios.
- Preserve the existing default behavior and unrelated features.
- Determine appropriate bounds, migration behavior, regression tests and validation requirements before implementing a production change.

An isolated virtual-pump prototype is available for inspection at https://github.com/yosepito/AndroidAPS/tree/o5-virtual-absorption-40 . It has not been validated by a complete Android build or by clinical testing. Its simulation-specific configuration and driver exclusions are deliberately not included in this review branch.

Related upstream discussions: [#3976](https://github.com/nightscout/AndroidAPS/issues/3976), [#3359](https://github.com/nightscout/AndroidAPS/issues/3359).

In keeping with the upstream [contribution guidelines](https://github.com/nightscout/AndroidAPS/blob/dev/CONTRIBUTING.md), this document is intended as analysis for maintainers, not as an AI-generated code contribution or an approved therapeutic configuration.
