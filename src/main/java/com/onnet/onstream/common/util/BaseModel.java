package com.onnet.onstream.common.util;

import org.springframework.data.annotation.Id;

/**
 * @author sridhar
 * Base class for all MongoDB model classes that has an id property.
 */

public class BaseModel {

    @Id
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /*
     * Note:
     *
     * Having hashcode + equals is more complicated than simply comparing ObjectIds since
     * it does not provide a way to properly compare models that have not been saved yet.
     */
}
