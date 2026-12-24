package com.jarvis.launcher.ai

data class ProviderSpec(
    val id: String,
    val name: String,
    val defaultModel: String,
    val baseUrl: String,
    val kind: Kind
) {
    enum class Kind { OPENAI_COMPAT, ANTHROPIC, GEMINI }
}

val Providers = listOf(
    ProviderSpec("openai", "OpenAI", "gpt-4o-mini", "https://api.openai.com/v1", ProviderSpec.Kind.OPENAI_COMPAT),
    ProviderSpec("openrouter", "OpenRouter", "openai/gpt-4o-mini", "https://openrouter.ai/api/v1", ProviderSpec.Kind.OPENAI_COMPAT),
    ProviderSpec("groq", "Groq", "llama-3.3-70b-versatile", "https://api.groq.com/openai/v1", ProviderSpec.Kind.OPENAI_COMPAT),
    ProviderSpec("mistral", "Mistral AI", "mistral-small-latest", "https://api.mistral.ai/v1", ProviderSpec.Kind.OPENAI_COMPAT),
    ProviderSpec("anthropic", "Anthropic", "claude-3-5-haiku-latest", "https://api.anthropic.com/v1", ProviderSpec.Kind.ANTHROPIC),
    ProviderSpec("gemini", "Google Gemini", "gemini-1.5-flash", "https://generativelanguage.googleapis.com/v1beta", ProviderSpec.Kind.GEMINI)
)

fun providerById(id: String): ProviderSpec? = Providers.firstOrNull { it.id == id }
