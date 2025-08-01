package kz.com.caravan.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import kz.com.caravan.util.Utils;
import lombok.*;
import org.springframework.data.annotation.Transient;

import java.io.Serial;
import java.io.Serializable;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocalizedContent implements Serializable {
    @Serial
    @Transient
    private static final long serialVersionUID = 1L;

    private String kaz;
    private String ru;
    private String eng;

    @JsonIgnore
    public String getLocalizedTitle() {
        var lang = Utils.getCurrentLanguage();
        return switch (lang) {
            case ENG -> eng;
            case RU -> ru;
            case KAZ -> kaz;
        };
    }
}