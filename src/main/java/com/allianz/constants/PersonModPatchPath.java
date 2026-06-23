package com.allianz.constants;

import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;

import com.allianz.constants.requestenums.PatchOperation;
import com.google.gson.annotations.SerializedName;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PersonModPatchPath {
  @SerializedName("/vulnerability")
  VULNERABILITY("/vulnerability", List.of(ADD, REPLACE)),
  @SerializedName("/vatId")
  VAT_ID("/vatId", List.of(ADD, REPLACE));

  private final String path;
  private final List<PatchOperation> availableOperations;

  @Override
  public String toString() {
    return this.path;
  }

  public static List<String> getValues() {
    return Arrays.stream(values()).map(PersonModPatchPath::getPath).collect(Collectors.toList());
  }
}
