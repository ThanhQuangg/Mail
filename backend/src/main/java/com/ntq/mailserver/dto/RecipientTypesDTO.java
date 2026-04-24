package com.ntq.mailserver.dto;

public class RecipientTypesDTO {
    private Integer id;
    private String typeName; // Loại người nhận (TO, CC, BCC)


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String type_name) {
        this.typeName = type_name;
    }
}
