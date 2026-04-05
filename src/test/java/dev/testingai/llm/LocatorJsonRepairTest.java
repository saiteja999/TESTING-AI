package dev.testingai.llm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LocatorJsonRepairTest {

  @Test
  void insertsCommaBetweenAdjacentObjects() {
    String bad = "[{\"a\":1}{\"b\":2}]";
    String fixed = LocatorJsonRepair.insertCommasBetweenAdjacentObjects(bad);
    assertEquals("[{\"a\":1},{\"b\":2}]", fixed);
  }
}
