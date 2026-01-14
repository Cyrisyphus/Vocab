package com.example.vocab

object AiPrompts {

    fun createCardPrompt(word: String): String {
        return """
        For the word "$word", provide a JSON object with the following structure:
        {
          "pronunciation": "Provide the abbreviated part of speech for the word in parenthesis, then provide the phonetic pronunciation of the word in a simple, easy-to-read format. Use only familiar English sounds, syllables, or word approximations, and avoid any technical phonetic symbols (like IPA) or complex terminology. Break the pronunciation into syllables using hyphens, and capitalize the stressed syllable. If the word has multiple common pronunciations, provide the most common one. Be sure to provide an extremely accurate pronunciation. For the part of speech write '(n)' for noun, '(prn)' for pronoun, '(adj)' for adjective, '(adv)' for adverb, '(v)' for verb, '(prp)' for preposition, '(cnj)' for conjunction, and '(int)' for interjection. all that should be displayed is a single line of text consisting of the abbreviation for the part of speech in parenthesis, a space, and the pronunciation.",
          "definition": "Provide the definition of the word. be concise and succinct, yet thorough, detailed, and precise. prioritize the definition's accuracy over its brevity. do not include the word itself in the response. do not include the part of speech. the only text in the response should be the definition itself. Be sure to provide a highly accurate definition.",
          "synonyms": "Provide a list of the closest synonyms of the word. give the list in a sentence format with commas separating each synonym. you should only give single words for the synonyms, but a very short phrase is allowed if it is far more precise than a single word. do not include the word 'and' in the list, simply list each word, one after the other, separated by commas. do not capitalize the first letter of the first word. do not include a period at the end.",
          "exampleSentence1": "Provide a sample sentence using the word. the sentence must make the word's definition understandable via the context of the sentence. the sentence should not be overly complex or overly long, but the priority is not simplicity or brevity, the priority is crafting a sentence that enables someone unfamiliar with the word to grasp its meaning through the sentence's context. be creative and come up with a new sentence.",
          "exampleSentence2": "Provide a different sample sentence using the word. the sentence must make the word's definition understandable via the context of the sentence. the sentence should not be overly complex or overly long, but the priority is not simplicity or brevity, the priority is crafting a sentence that enables someone unfamiliar with the word to grasp its meaning through the sentence's context. be creative and come up with a new sentence."
        }
        Do not include any text or formatting outside of the JSON object.
        """.trimIndent()
    }

    // --- NEW PROMPTS FOR REGENERATING INDIVIDUAL FIELDS ---

    fun regeneratePronunciationPrompt(word: String): String {
        return "Provide the abbreviated part of speech of the word '$word' in parenthesis, then provide the phonetic pronunciation of the word '$word' in a simple, easy-to-read format. Use only familiar English sounds, syllables, or word approximations, and avoid any technical phonetic symbols (like IPA) or complex terminology. Break the pronunciation into syllables using hyphens, and capitalize the stressed syllable. If the word has multiple common pronunciations, provide the most common one. Be sure to provide an extremely accurate pronunciation. For the part of speech write '(n)' for noun, '(prn)' for pronoun, '(adj)' for adjective, '(adv)' for adverb, '(v)' for verb, '(prp)' for preposition, '(cnj)' for conjunction, and '(int)' for interjection. all that should be displayed is a single line of text consisting of the abbreviation for the part of speech in parenthesis, a space, and the pronunciation."
    }

    fun regenerateDefinitionPrompt(word: String): String {
        return "Provide the definition of the word '$word'. be concise and succinct, yet thorough, detailed, and precise. prioritize the definition's accuracy over its brevity. do not include the word itself in the response. do not include the part of speech. the only text in the response should be the definition itself. Be sure to provide a highly accurate definition."
    }

    fun regenerateSynonymsPrompt(word: String): String {
        return "Provide a list of the closest synonyms of the word '$word'. give the list in a sentence format with commas separating each synonym. you should only give single words for the synonyms, but a very short phrase is allowed if it is far more precise than a single word. do not include the word 'and' in the list, simply list each word, one after the other, separated by commas. do not capitalize the first letter of the first word. do not include a period at the end."
    }

    fun regenerateExampleSentencePrompt(word: String, existingSentences: List<String>): String {
        // This joins all the existing sentences into a block of text
        val sentencesToAvoid = existingSentences.joinToString(separator = "\n- ")

        return """
        Provide a different sample sentence using the word '$word'. the sentence must make the word's definition understandable via the context of the sentence. the sentence should not be overly complex or overly long, but the priority is not simplicity or brevity, the priority is crafting a sentence that enables someone unfamiliar with the word to grasp its meaning through the sentence's context. be creative and come up with a new sentence.

        IMPORTANT: The new sentence must be completely different from the following existing sentences:
        - $sentencesToAvoid

        Give only the new sentence itself.
        """.trimIndent()
    }
}