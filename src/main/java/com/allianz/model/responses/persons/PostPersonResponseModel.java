package com.allianz.model.responses.persons;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
@Data
public class PostPersonResponseModel {
  private String intPersonId;
  private String extPersonId;
}
