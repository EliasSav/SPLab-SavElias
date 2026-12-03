package com.example.carlog.dto;

import java.time.LocalDate;

/**
 * Body for adding any child in the tree. Only the fields needed by the given type are used:
 *  system       -> name
 *  intervention -> name, performedOn, kind
 *  note         -> text
 *  photo        -> url, caption
 *  part         -> partName, quantity, unitPrice
 *  mileage      -> km
 */
public record ElementRequest(String type,
                             String name,
                             LocalDate performedOn,
                             String kind,
                             String text,
                             String url,
                             String caption,
                             String partName,
                             Integer quantity,
                             Double unitPrice,
                             Integer km) {

    public ElementRequest withType(String newType) {
        return new ElementRequest(newType, name, performedOn, kind, text, url, caption,
                partName, quantity, unitPrice, km);
    }
}
