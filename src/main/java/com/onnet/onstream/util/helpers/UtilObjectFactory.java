
package com.onnet.onstream.util.helpers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class UtilObjectFactory {

  public static Pageable getPageable(int pageNumber, int pageSize, String sortBy, String sortOrder,
      String searchKeyword) {

    Sort sort = sortOrder.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
        : Sort.by(sortBy).descending();

    // Decresing pagenumber by 1, because index starts from 0
    Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, sort);

    return pageable;
  }



 /*public static Pageable getPageable(int pageNumber, int pageSize, String sortBy, String sortOrder) {

    Sort sort = sortOrder.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
        : Sort.by(sortBy).descending();

    // Decresing pagenumber by 1, because index starts from 0
    Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, sort);

    return pageable;
  }*/

}
