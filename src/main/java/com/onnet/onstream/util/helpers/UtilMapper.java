package com.onnet.onstream.util.helpers;

import org.springframework.data.domain.Page;

import com.onnet.onstream.util.model.Metadata;



public class UtilMapper {

  public static <T> void setMetadata(Metadata metadata, Page<T> page) {
    metadata.setPageNumber(page.getNumber() + 1);
    metadata.setTotalPageCount(page.getTotalPages());
    metadata.setPageElementCount(page.getNumberOfElements());
    metadata.setTotalElementCount(page.getTotalElements());
  }

  /*public static void setOtpData(Otp savedOtp, Otp otp) {
	    savedOtp.setOtp(otp.getOtp());
	    savedOtp.setValidDuration(otp.getValidDuration());
	  }*/

}