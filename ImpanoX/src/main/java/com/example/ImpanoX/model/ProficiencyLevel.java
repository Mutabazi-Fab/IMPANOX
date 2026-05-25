package com.example.ImpanoX.model;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum ProficiencyLevel {
  BEGINNER(
      "Needs Supervision",
      "Cannot complete tasks without guidance; still learning the basics."
  ),

  INTERMEDIATE(
      "Independent",
      "Can handle standard daily tasks independently without supervision."
  ),
  ADVANCED(
      "Leader / Trainer",
      "Can teach others, solve complex problems, and optimize processes."
  );

  private final String label;
  private final String definition;

  ProficiencyLevel(String label, String definition) {
    this.label = label;
    this.definition =definition;
  }

  public String getLabel() {
    return label;
  }

  public String getDefinition() {
    return definition;
  }
}

