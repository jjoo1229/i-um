package com.ium.api.museum;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
record KcisaCollectionResponse(
        Header header,
        Body body
) {
    boolean isSuccess() {
        return header != null && "0000".equals(header.resultCode());
    }

    List<Item> items() {
        if (body == null || body.items() == null || body.items().item() == null) {
            return List.of();
        }
        return body.items().item();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Header(String resultCode, String resultMsg) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Body(Items items, String numOfRows, String pageNo, String totalCount) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Items(List<Item> item) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Item(
            String title,
            String issuedDate,
            String sizing,
            String description,
            String artist,
            String url,
            String collectedDate,
            String localId,
            String regDt,
            String subDescription
    ) {
    }
}
