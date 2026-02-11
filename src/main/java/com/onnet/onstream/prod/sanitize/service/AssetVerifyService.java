package com.onnet.onstream.prod.sanitize.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.onnet.onstream.prod.dto.ImageVo;
import com.onnet.onstream.prod.sanitize.model.ProviderInfo;
import com.onnet.onstream.prod.sanitize.validate.ImageValidate;
import com.onnet.onstream.util.helpers.SlugUtil;

@Service
public class AssetVerifyService {

	private static final Logger logger = LoggerFactory.getLogger(AssetVerifyService.class);

	private final ProviderService providerService;
	private final ImageValidate validateImage;

	public AssetVerifyService(ProviderService providerService, ImageValidate validateImage) {
		this.providerService = providerService;
		this.validateImage = validateImage;
	}

	private static final Map<String, String> LANGUAGE_CACHE = new HashMap<>();
	static {
		LANGUAGE_CACHE.put("afar", "aa");
		LANGUAGE_CACHE.put("abkhazian", "ab");
		LANGUAGE_CACHE.put("avestan", "ae");
		LANGUAGE_CACHE.put("afrikaans", "af");
		LANGUAGE_CACHE.put("akan", "ak");
		LANGUAGE_CACHE.put("amharic", "am");
		LANGUAGE_CACHE.put("aragonese", "an");
		LANGUAGE_CACHE.put("arabic", "ar");
		LANGUAGE_CACHE.put("assamese", "as");
		LANGUAGE_CACHE.put("avaric", "av");
		LANGUAGE_CACHE.put("aymara", "ay");
		LANGUAGE_CACHE.put("azerbaijani", "az");
		LANGUAGE_CACHE.put("bashkir", "ba");
		LANGUAGE_CACHE.put("belarusian", "be");
		LANGUAGE_CACHE.put("bulgarian", "bg");
		LANGUAGE_CACHE.put("bihari", "bh");
		LANGUAGE_CACHE.put("bislama", "bi");
		LANGUAGE_CACHE.put("bambara", "bm");
		LANGUAGE_CACHE.put("bengali", "bn");
		LANGUAGE_CACHE.put("tibetan", "bo");
		LANGUAGE_CACHE.put("breton", "br");
		LANGUAGE_CACHE.put("bosnian", "bs");
		LANGUAGE_CACHE.put("catalan", "ca");
		LANGUAGE_CACHE.put("chechen", "ce");
		LANGUAGE_CACHE.put("chamorro", "ch");
		LANGUAGE_CACHE.put("corsican", "co");
		LANGUAGE_CACHE.put("cree", "cr");
		LANGUAGE_CACHE.put("czech", "cs");
		LANGUAGE_CACHE.put("church slavic", "cu");
		LANGUAGE_CACHE.put("chuvash", "cv");
		LANGUAGE_CACHE.put("welsh", "cy");
		LANGUAGE_CACHE.put("danish", "da");
		LANGUAGE_CACHE.put("german", "de");
		LANGUAGE_CACHE.put("divehi", "dv");
		LANGUAGE_CACHE.put("dzongkha", "dz");
		LANGUAGE_CACHE.put("ewe", "ee");
		LANGUAGE_CACHE.put("greek", "el");
		LANGUAGE_CACHE.put("english", "en");
		LANGUAGE_CACHE.put("esperanto", "eo");
		LANGUAGE_CACHE.put("spanish", "es");
		LANGUAGE_CACHE.put("estonian", "et");
		LANGUAGE_CACHE.put("basque", "eu");
		LANGUAGE_CACHE.put("persian", "fa");
		LANGUAGE_CACHE.put("fulah", "ff");
		LANGUAGE_CACHE.put("finnish", "fi");
		LANGUAGE_CACHE.put("fijian", "fj");
		LANGUAGE_CACHE.put("faroese", "fo");
		LANGUAGE_CACHE.put("french", "fr");
		LANGUAGE_CACHE.put("western frisian", "fy");
		LANGUAGE_CACHE.put("irish", "ga");
		LANGUAGE_CACHE.put("scottish gaelic", "gd");
		LANGUAGE_CACHE.put("galician", "gl");
		LANGUAGE_CACHE.put("guarani", "gn");
		LANGUAGE_CACHE.put("gujarati", "gu");
		LANGUAGE_CACHE.put("hausa", "ha");
		LANGUAGE_CACHE.put("hebrew", "he");
		LANGUAGE_CACHE.put("hindi", "hi");
		LANGUAGE_CACHE.put("hiri motu", "ho");
		LANGUAGE_CACHE.put("croatian", "hr");
		LANGUAGE_CACHE.put("haitian", "ht");
		LANGUAGE_CACHE.put("hungarian", "hu");
		LANGUAGE_CACHE.put("armenian", "hy");
		LANGUAGE_CACHE.put("herero", "hz");
		LANGUAGE_CACHE.put("interlingua", "ia");
		LANGUAGE_CACHE.put("indonesian", "id");
		LANGUAGE_CACHE.put("interlingue", "ie");
		LANGUAGE_CACHE.put("igbo", "ig");
		LANGUAGE_CACHE.put("sichuan yi", "ii");
		LANGUAGE_CACHE.put("inupiaq", "ik");
		LANGUAGE_CACHE.put("ido", "io");
		LANGUAGE_CACHE.put("icelandic", "is");
		LANGUAGE_CACHE.put("italian", "it");
		LANGUAGE_CACHE.put("inuktitut", "iu");
		LANGUAGE_CACHE.put("japanese", "ja");
		LANGUAGE_CACHE.put("javanese", "jv");
		LANGUAGE_CACHE.put("georgian", "ka");
		LANGUAGE_CACHE.put("kongo", "kg");
		LANGUAGE_CACHE.put("kikuyu", "ki");
		LANGUAGE_CACHE.put("kuanyama", "kj");
		LANGUAGE_CACHE.put("kazakh", "kk");
		LANGUAGE_CACHE.put("kalaallisut", "kl");
		LANGUAGE_CACHE.put("central khmer", "km");
		LANGUAGE_CACHE.put("kannada", "kn");
		LANGUAGE_CACHE.put("korean", "ko");
		LANGUAGE_CACHE.put("kanuri", "kr");
		LANGUAGE_CACHE.put("kashmiri", "ks");
		LANGUAGE_CACHE.put("kurdish", "ku");
		LANGUAGE_CACHE.put("komi", "kv");
		LANGUAGE_CACHE.put("cornish", "kw");
		LANGUAGE_CACHE.put("kirghiz", "ky");
		LANGUAGE_CACHE.put("latin", "la");
		LANGUAGE_CACHE.put("luxembourgish", "lb");
		LANGUAGE_CACHE.put("ganda", "lg");
		LANGUAGE_CACHE.put("limburgan", "li");
		LANGUAGE_CACHE.put("lingala", "ln");
		LANGUAGE_CACHE.put("lao", "lo");
		LANGUAGE_CACHE.put("lithuanian", "lt");
		LANGUAGE_CACHE.put("luba-katanga", "lu");
		LANGUAGE_CACHE.put("latvian", "lv");
		LANGUAGE_CACHE.put("malagasy", "mg");
		LANGUAGE_CACHE.put("marshallese", "mh");
		LANGUAGE_CACHE.put("maori", "mi");
		LANGUAGE_CACHE.put("macedonian", "mk");
		LANGUAGE_CACHE.put("malayalam", "ml");
		LANGUAGE_CACHE.put("mongolian", "mn");
		LANGUAGE_CACHE.put("marathi", "mr");
		LANGUAGE_CACHE.put("malay", "ms");
		LANGUAGE_CACHE.put("maltese", "mt");
		LANGUAGE_CACHE.put("burmese", "my");
		LANGUAGE_CACHE.put("nauru", "na");
		LANGUAGE_CACHE.put("bokmål norwegian", "nb");
		LANGUAGE_CACHE.put("north ndebele", "nd");
		LANGUAGE_CACHE.put("nepali", "ne");
		LANGUAGE_CACHE.put("ndonga", "ng");
		LANGUAGE_CACHE.put("dutch", "nl");
		LANGUAGE_CACHE.put("nynorsk norwegian", "nn");
		LANGUAGE_CACHE.put("norwegian", "no");
		LANGUAGE_CACHE.put("south ndebele", "nr");
		LANGUAGE_CACHE.put("navajo", "nv");
		LANGUAGE_CACHE.put("chichewa", "ny");
		LANGUAGE_CACHE.put("occitan", "oc");
		LANGUAGE_CACHE.put("ojibwa", "oj");
		LANGUAGE_CACHE.put("oromo", "om");
		LANGUAGE_CACHE.put("oriya", "or");
		LANGUAGE_CACHE.put("ossetian", "os");
		LANGUAGE_CACHE.put("panjabi", "pa");
		LANGUAGE_CACHE.put("pali", "pi");
		LANGUAGE_CACHE.put("polish", "pl");
		LANGUAGE_CACHE.put("pushto", "ps");
		LANGUAGE_CACHE.put("portuguese", "pt");
		LANGUAGE_CACHE.put("quechua", "qu");
		LANGUAGE_CACHE.put("romansh", "rm");
		LANGUAGE_CACHE.put("rundi", "rn");
		LANGUAGE_CACHE.put("romanian", "ro");
		LANGUAGE_CACHE.put("russian", "ru");
		LANGUAGE_CACHE.put("kinyarwanda", "rw");
		LANGUAGE_CACHE.put("sanskrit", "sa");
		LANGUAGE_CACHE.put("sardinian", "sc");
		LANGUAGE_CACHE.put("sindhi", "sd");
		LANGUAGE_CACHE.put("northern sami", "se");
		LANGUAGE_CACHE.put("sango", "sg");
		LANGUAGE_CACHE.put("sinhala", "si");
		LANGUAGE_CACHE.put("slovak", "sk");
		LANGUAGE_CACHE.put("slovenian", "sl");
		LANGUAGE_CACHE.put("samoan", "sm");
		LANGUAGE_CACHE.put("shona", "sn");
		LANGUAGE_CACHE.put("somali", "so");
		LANGUAGE_CACHE.put("albanian", "sq");
		LANGUAGE_CACHE.put("serbian", "sr");
		LANGUAGE_CACHE.put("swati", "ss");
		LANGUAGE_CACHE.put("sotho", "st");
		LANGUAGE_CACHE.put("sundanese", "su");
		LANGUAGE_CACHE.put("swedish", "sv");
		LANGUAGE_CACHE.put("swahili", "sw");
		LANGUAGE_CACHE.put("tamil", "ta");
		LANGUAGE_CACHE.put("telugu", "te");
		LANGUAGE_CACHE.put("tajik", "tg");
		LANGUAGE_CACHE.put("thai", "th");
		LANGUAGE_CACHE.put("tigrinya", "ti");
		LANGUAGE_CACHE.put("turkmen", "tk");
		LANGUAGE_CACHE.put("tagalog", "tl");
		LANGUAGE_CACHE.put("tswana", "tn");
		LANGUAGE_CACHE.put("tonga", "to");
		LANGUAGE_CACHE.put("turkish", "tr");
		LANGUAGE_CACHE.put("tsonga", "ts");
		LANGUAGE_CACHE.put("tatar", "tt");
		LANGUAGE_CACHE.put("twi", "tw");
		LANGUAGE_CACHE.put("tahitian", "ty");
		LANGUAGE_CACHE.put("uighur", "ug");
		LANGUAGE_CACHE.put("ukrainian", "uk");
		LANGUAGE_CACHE.put("urdu", "ur");
		LANGUAGE_CACHE.put("uzbek", "uz");
		LANGUAGE_CACHE.put("venda", "ve");
		LANGUAGE_CACHE.put("vietnamese", "vi");
		LANGUAGE_CACHE.put("volapük", "vo");
		LANGUAGE_CACHE.put("walloon", "wa");
		LANGUAGE_CACHE.put("wolof", "wo");
		LANGUAGE_CACHE.put("xhosa", "xh");
		LANGUAGE_CACHE.put("yiddish", "yi");
		LANGUAGE_CACHE.put("yoruba", "yo");
		LANGUAGE_CACHE.put("zhuang", "za");
		LANGUAGE_CACHE.put("chinese", "zh");
		LANGUAGE_CACHE.put("zulu", "zu");
		LANGUAGE_CACHE.put("english", "en");
		LANGUAGE_CACHE.put("hindi", "hi");
		LANGUAGE_CACHE.put("spanish", "es");
		LANGUAGE_CACHE.put("french", "fr");
		LANGUAGE_CACHE.put("german", "de");
		LANGUAGE_CACHE.put("italian", "it");
		LANGUAGE_CACHE.put("portuguese", "pt");
		LANGUAGE_CACHE.put("russian", "ru");
		LANGUAGE_CACHE.put("japanese", "ja");
		LANGUAGE_CACHE.put("korean", "ko");
		LANGUAGE_CACHE.put("chinese", "zh");
		LANGUAGE_CACHE.put("arabic", "ar");

		// Indian languages (including regional)
		LANGUAGE_CACHE.put("bhojpuri", "bho");
		LANGUAGE_CACHE.put("awadhi", "awa");
		LANGUAGE_CACHE.put("bagheli", "bfy");
		LANGUAGE_CACHE.put("chhattisgarhi", "hne");
		LANGUAGE_CACHE.put("magahi", "mag");
		LANGUAGE_CACHE.put("maithili", "mai");
		LANGUAGE_CACHE.put("marwari", "mwr");
		LANGUAGE_CACHE.put("santali", "sat");
		LANGUAGE_CACHE.put("sanskrit", "sa");
		LANGUAGE_CACHE.put("tamil", "ta");
		LANGUAGE_CACHE.put("telugu", "te");
		LANGUAGE_CACHE.put("kannada", "kn");
		LANGUAGE_CACHE.put("malayalam", "ml");
		LANGUAGE_CACHE.put("bengali", "bn");
		LANGUAGE_CACHE.put("bangla", "bn");
		LANGUAGE_CACHE.put("gujarati", "gu");
		LANGUAGE_CACHE.put("marathi", "mr");
		LANGUAGE_CACHE.put("punjabi", "pa");
		LANGUAGE_CACHE.put("odiya", "or");
		LANGUAGE_CACHE.put("assamese", "as");
		LANGUAGE_CACHE.put("kashmiri", "ks");
		LANGUAGE_CACHE.put("Rajasthani", "raj");
		LANGUAGE_CACHE.put("konkani", "kok");
		LANGUAGE_CACHE.put("manipuri", "mni");
		LANGUAGE_CACHE.put("nepali", "ne");
		LANGUAGE_CACHE.put("sindhi", "sd");
		LANGUAGE_CACHE.put("dogri", "doi");
		LANGUAGE_CACHE.put("urdu", "ur");
		LANGUAGE_CACHE.put("garhwali", "gbm");
		LANGUAGE_CACHE.put("kumaoni", "kfy");
		LANGUAGE_CACHE.put("tulu", "tcy");
		LANGUAGE_CACHE.put("kodava", "kfa");
		LANGUAGE_CACHE.put("bodo", "brx");
		LANGUAGE_CACHE.put("khasi", "kha");
		LANGUAGE_CACHE.put("mizo", "lus");
		LANGUAGE_CACHE.put("nagamese", "nag");
		LANGUAGE_CACHE.put("oriya", "or");
		LANGUAGE_CACHE.put("odia", "or");
		LANGUAGE_CACHE.put("urdu", "ur");
		LANGUAGE_CACHE.put("hinglish", "hi-en");
		LANGUAGE_CACHE.put("deccani", "te");
	}

	Map<String, String> ISO3_TO_LANG = Map.ofEntries(Map.entry("sa", "sanskrit"), Map.entry("ta", "tamil"),
			Map.entry("te", "telugu"), Map.entry("kn", "kannada"), Map.entry("ml", "malayalam"),
			Map.entry("bn", "bengali"), // Also "bangla"
			Map.entry("gu", "gujarati"), Map.entry("mr", "marathi"), Map.entry("pa", "punjabi"),
			Map.entry("or", "odia"), // Also "oriya", "odiya"
			Map.entry("as", "assamese"), Map.entry("ks", "kashmiri"), Map.entry("ne", "nepali"),
			Map.entry("sd", "sindhi"), Map.entry("ur", "urdu"), Map.entry("raj", "rajasthani"),

			// ISO 639-3 codes
			Map.entry("bho", "bhojpuri"), Map.entry("awa", "awadhi"), Map.entry("bfy", "bagheli"),
			Map.entry("hne", "chhattisgarhi"), Map.entry("mag", "magahi"), Map.entry("mai", "maithili"),
			Map.entry("mwr", "marwari"), Map.entry("sat", "santali"), Map.entry("san", "sanskrit"),
			Map.entry("tam", "tamil"), Map.entry("tel", "telugu"), Map.entry("kan", "kannada"),
			Map.entry("mal", "malayalam"), Map.entry("ben", "bengali"), Map.entry("guj", "gujarati"),
			Map.entry("mar", "marathi"), Map.entry("pan", "punjabi"), Map.entry("ori", "odia"),
			Map.entry("asm", "assamese"), Map.entry("kas", "kashmiri"), Map.entry("kok", "konkani"),
			Map.entry("mni", "manipuri"), Map.entry("nep", "nepali"), Map.entry("snd", "sindhi"),
			Map.entry("doi", "dogri"), Map.entry("urd", "urdu"), Map.entry("gbm", "garhwali"),
			Map.entry("kfy", "kumaoni"), Map.entry("tcy", "tulu"), Map.entry("kfa", "kodava"), Map.entry("brx", "bodo"),
			Map.entry("kha", "khasi"), Map.entry("lus", "mizo"), Map.entry("nag", "nagamese"),

			Map.entry("hi-en", "hinglish"));

	public String getIsoCode(String values) {
		if (values == null || values.isEmpty()) {
			return null;
		}
		return LANGUAGE_CACHE.getOrDefault(values.toLowerCase(), null);
	}

	public String getRegionalLang(String values) {
		if (values == null || values.isEmpty()) {
			return null;
		}
		return ISO3_TO_LANG.getOrDefault(values.toLowerCase(), null);
	}

	public ProviderInfo verifyProvider(String name, String id, String url, String sourceName) {
		logger.debug("Verifying network with name: {}", name);
		ProviderInfo provider = null;
		if (id != null && !id.isEmpty()) {
			switch (sourceName) {
			case "onnet":
				provider = providerService.getPrviderByOnnetId(id);
				break;
			case "jwdb":
				provider = providerService.getProviderByJwdbId(id);
				break;
			case "tmdb":
				provider = providerService.getProviderByTmdbId(id);
				break;
			default:
				break;
			}
		}

		if (provider == null) {
			String slug = SlugUtil.getSlug(name);
			provider = providerService.findByNameOrSlug(name, slug).orElse(null);
			if (provider == null) {
				provider = providerService.createNewProvider(name, slug, id, sourceName, url);
			}
		}
		if (provider != null) {
			provider = providerService.updateProvider(provider, id, sourceName, url);
		}

		return provider;
	}

	public Set<String> getAllLanguages() {
		return LANGUAGE_CACHE.keySet();
	}

	public int getWidth(String type) {
		switch (type) {
		case "banner":
			return 768;
		case "poster":
			return 320;
		case "backdrop":
			return 768;
		case "logo":
			return 0;
		default:
			return -1;
		}
	}

	public int getHeight(String type) {
		switch (type) {
		case "banner":
			return 432;
		case "poster":
			return 480;
		case "backdrop":
			return 432;
		case "logo":
			return 0;
		default:
			return -1;
		}
	}

	public ImageVo validateImage(String type, String url, String lang) {
		ImageVo image = validateImage.validateImage(type, url, lang);
		if (image != null) {
			if (image.width == image.height && !image.type.equalsIgnoreCase("logo")) {
				image.type = image.type + "-square";
			}
			if (image.width > image.height && image.type.equalsIgnoreCase("poster")) {
				image.type = image.lang.isEmpty() ? "banner" : "backdrop";
			}
			if (image.width < image.height
					&& (image.type.equalsIgnoreCase("backdrop") || image.type.equalsIgnoreCase("banner"))) {
				image.type = "poster";
			}
		}
		return image;
	}

}