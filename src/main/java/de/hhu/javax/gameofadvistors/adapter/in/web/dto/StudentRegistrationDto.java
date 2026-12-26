package de.hhu.javax.gameofadvistors.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;

/**
 * Data Transfer Object for student registration form. This is part of the adapter layer and is used
 * only for web form binding.
 */
public class StudentRegistrationDto {

  @NotBlank(message = "Vorname ist erforderlich")
  private String firstname;

  @NotBlank(message = "Nachname ist erforderlich")
  private String lastname;

  @NotBlank(message = "Unikennung ist erforderlich")
  @Size(min = 6, max = 7, message = "Unikennung muss 6-7 Zeichen haben")
  private String unikennung;

  private ArrayList<String> interessen;

  public StudentRegistrationDto() {}

  public String getFirstname() {
    return firstname;
  }

  public void setFirstname(String firstname) {
    this.firstname = firstname;
  }

  public String getLastname() {
    return lastname;
  }

  public void setLastname(String lastname) {
    this.lastname = lastname;
  }

  public String getUnikennung() {
    return unikennung;
  }

  public void setUnikennung(String unikennung) {
    this.unikennung = unikennung;
  }

  public ArrayList<String> getInteressen() {
    return interessen;
  }

  public void setInteressen(ArrayList<String> interessen) {
    this.interessen = interessen;
  }
}
