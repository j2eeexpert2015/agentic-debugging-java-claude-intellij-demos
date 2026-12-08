package org.learningfromexperience.backoffice.productcodes;

import org.springframework.stereotype.Component;

import java.util.Locale;

/** Product codes arrive typed by hand or scanned from labels: "sku-208", " SKU 208", "SKU\u2013208". */
@Component
public class ProductCodeNormalizer {

    public String normalize(String code) {
        if (code == null) {
            return "";
        }
        return code.strip()
                .toUpperCase(Locale.ROOT)
                .replace('\u2013', '-')
                .replace(" ", "")
                .replace("-", "");
    }
}
