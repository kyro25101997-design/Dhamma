# AI Dhamma Content Classification

## Goal
Organize the Dhamma library by the actual subject and purpose of each item. Classification must cover Dhamma talks, gāthā (ဂါထာ), paritta (ပရိတ်တော်), sutta (သုတ်တော်), Abhidhamma, Paṭṭhāna, and devotional/puja recitations.

## Core behavior
- Use AI-assisted semantic classification, not title-only keyword matching.
- Analyze available metadata and text/transcripts. Audio may be transcribed only when a reliable speech-to-text pipeline is available.
- Assign multiple relevant categories when an item genuinely spans topics.
- Group semantically similar items while retaining each original recording as a separate item.
- Show a confidence level and a short explanation for each suggested category.
- Send low-confidence or ambiguous items to a review queue; never force a guess.
- Allow a human editor to accept, remove, or add labels. Preserve an audit trail of manual corrections.
- Keep the original audio, Pali text, Burmese text, titles, and source attribution unchanged. AI labels are metadata only.
- Do not invent scripture, translations, attribution, benefits, or doctrinal claims.

## Initial top-level categories
1. တရားတော်
2. ဂါထာ
3. ပရိတ်တော်
4. သုတ်တော်
5. အဘိဓမ္မာ
6. ပဋ္ဌာန်း
7. ဘုရားရှိခိုးနှင့် ပူဇော်မှု
8. ပရိတ်ရွတ်ဖတ်ခြင်း / ပရိတ်ပွဲ
9. တရားထိုင်ခြင်းနှင့် ဘာဝနာ
10. အခြား / စိစစ်ရန်

## Suggested topic tags
- မေတ္တာ၊ ကရုဏာ၊ မုဒိတာ၊ ဥပေက္ခာ
- သတိပဋ္ဌာန်၊ ဝိပဿနာ၊ သမထ
- ကံနှင့် ကံ၏အကျိုး၊ သီလ၊ သမာဓိ၊ ပညာ
- ခန္ဓာငါးပါး၊ အာယတန၊ ဓာတ်၊ ပဋိစ္စသမုပ္ပါဒ်
- ဘုရားဂုဏ်တော်၊ တရားဂုဏ်တော်၊ သံဃာဂုဏ်တော်
- အောင်ခြင်း၊ မင်္ဂလာ၊ ကာကွယ်စောင့်ရှောက်ခြင်း၊ အမျှဝေခြင်း

## Important distinction
Content type and subject are separate dimensions. For example, a metta gāthā can have:
- Type: ဂါထာ
- Subject: မေတ္တာ
- Context: ပူဇော်မှု (if supported by its actual use)

A paritta item may also receive topic tags such as မေတ္တာ or မင်္ဂလာ. Do not collapse these dimensions into one label.

## User experience
- Browse by content type, topic, occasion, and teacher/speaker.
- A single item may appear in more than one relevant browse view without duplicating the underlying recording.
- Provide search across titles, transcripts, Pali/Burmese text, teachers, and AI-approved tags.
- Clearly mark AI-suggested labels until reviewed or accepted.

## Suggested processing flow
1. Import metadata and retain source information.
2. Normalize searchable text without altering the original text.
3. Use available transcript/text for semantic analysis.
4. Suggest content-type labels and topic tags independently.
5. Calculate confidence and provide a brief evidence snippet.
6. Auto-accept only high-confidence suggestions under configured rules; queue uncertain cases for human review.
7. Store labels separately from the original media record.

## Validation
- Test with known examples of gāthā, paritta, sutta, Dhamma talks, and mixed-topic recordings.
- Measure category precision and recall against a human-reviewed sample.
- Verify that ambiguous items are flagged instead of confidently misclassified.
- Verify that source files and original recordings remain byte-for-byte unchanged.

## Implementation note
This repository currently contains only a minimal README and no Android app source or build configuration. This document records the agreed feature requirements; the classifier cannot be integrated or built until the Android project source is present.
