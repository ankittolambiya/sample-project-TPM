package com.allianz.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.With;

@Data
@Builder
@With
@AllArgsConstructor
@NoArgsConstructor
public class BeneficiarySynchronization {
  private boolean personIsContractHolder;
  private String bpContractNumber;
  private String beneficiaryNumber;
}
