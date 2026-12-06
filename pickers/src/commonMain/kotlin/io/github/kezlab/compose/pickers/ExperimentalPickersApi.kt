package io.github.kezlab.compose.pickers

/**
 * Marks Compose-Pickers APIs that are not yet covered by the library's compatibility promise.
 *
 * Declarations annotated with [ExperimentalPickersApi] may change shape, behavior, or be removed in
 * any release, **including patch and minor releases after 1.0.0**. They are not subject to the
 * binary and source compatibility guarantees described in `docs/product/api-stability-policy.md`.
 * Experimental declarations are still recorded in the committed ABI dump so changes stay visible in
 * review.
 *
 * Using an experimental API produces a compiler warning. Opt in explicitly when you accept that
 * risk:
 *
 * ```kotlin
 * @OptIn(ExperimentalPickersApi::class)
 * @Composable
 * fun MyScreen() { /* uses an experimental picker API */ }
 * ```
 *
 * Or opt in for a whole module with the compiler argument
 * `-opt-in=io.github.kezlab.compose.pickers.ExperimentalPickersApi`.
 *
 * No declaration is annotated with this marker in `0.9.0`; it is the opt-in surface reserved for
 * new APIs that need real-world feedback before they are frozen.
 */
@RequiresOptIn(
    level = RequiresOptIn.Level.WARNING,
    message = "This Compose-Pickers API is experimental and may change or be removed without " +
            "notice. It is not covered by the library's compatibility guarantees."
)
@Retention(AnnotationRetention.BINARY)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.TYPEALIAS
)
public annotation class ExperimentalPickersApi
