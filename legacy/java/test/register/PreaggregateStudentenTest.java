package de.hhu.javax.gameofadvistors.authentification.register;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.util.AssertionErrors.assertEquals;

import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@Deprecated(forRemoval = true)
public class PreaggregateStudentenTest {

  private PreaggregateStudent student;

  @BeforeEach
  void setUp() {
    student = new PreaggregateStudent();
  }

  @Test
  void testSetAndGetFirstname() {
    String firstname = "Max";
    student.setFirstname(firstname);
    assertEquals(firstname, student.getFirstname());
  }

  @Test
  void testSetAndGetLastname() {
    String lastname = "Mustermann";
    student.setLastname(lastname);
    assertEquals(lastname, student.getLastname());
  }

  @Test
  void testSetAndGetUnikennung() {
    String unikennung = "xy12345";
    student.setUnikennung(unikennung);
    assertEquals(unikennung, student.getUnikennung());
  }

  @Test
  void testSetAndGetInteressen() {
    ArrayList<String> interessen = new ArrayList<>();
    interessen.add("Schach");
    interessen.add("Programmieren");
    student.setInteressen(interessen);
    assertEquals(interessen, student.getInteressen());
  }

  @Test
  void testDefaultInteressenIsNull() {
    assertNull(student.getInteressen());
  }

  @Test
  void testDefaultFirstnameIsNull() {
    assertNull(student.getFirstname());
  }

  @Test
  void testDefaultLastnameIsNull() {
    assertNull(student.getLastname());
  }

  @Test
  void testDefaultUnikennungIsNull() {
    assertNull(student.getUnikennung());
  }
}
