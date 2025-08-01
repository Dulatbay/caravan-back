package kz.com.caravan.util;

import kz.com.caravan.entity.enums.Language;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Utils {



    public static Language getCurrentLanguage() {
        var locale = LocaleContextHolder.getLocale();

        return Language.getLanguage(locale.getLanguage());
    }
}
