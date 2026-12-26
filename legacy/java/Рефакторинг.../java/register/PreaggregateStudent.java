package de.hhu.javax.gameofadvistors.authentification.register;

import de.hhu.javax.gameofadvistors.general_annotations_production.MayBeNull;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyBean;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @deprecated Use Student aggregate directly with factory methods instead. This class is kept for
 *     backward compatibility and will be removed in a future release.
 */
@Deprecated(forRemoval = true)
@FutureOrPresent
public class PreaggregateStudent {

  private static final Logger LOGGER = Logger.getLogger(PreaggregateStudent.class.getName());

  @NotBlank(message = "Vorname ist erforderlich")
  private String firstname;

  @NotBlank(message = "Nachname ist erforderlich")
  private String lastname;

  @NotBlank(message = "Unikennung ist erforderlich")
  @Size(min = 6, max = 7, message = "Unikennung muss 6-7 Zeichen haben")
  private String unikennung;

  @MayBeNull(permanent = true, forRemoval = false)
  private ArrayList<String> interessen;

  public PreaggregateStudent() {
    LOGGER.log(Level.INFO, "Das Studentenpreaggregat wurde geladen!");
  }

  private PreaggregateStudent(
      String firstname, String lastname, String unikennung, ArrayList<String> interessen) {
    this.firstname = firstname;
    this.lastname = lastname;
    this.unikennung = unikennung;
    this.interessen = interessen;
  }

  public PreaggregateStudent packPreaggregateStudent() {
    return new PreaggregateStudent(firstname, lastname, unikennung, interessen);
  }

  public String getFirstname() {
    return firstname;
  }

  public String getLastname() {
    return lastname;
  }

  public String getUnikennung() {
    return unikennung;
  }

  public ArrayList<String> getInteressen() {
    return interessen;
  }

  @LazyBean
  public void setFirstname(String firstname) {
    this.firstname = firstname;
  }

  @LazyBean
  public void setLastname(String lastname) {
    this.lastname = lastname;
  }

  @LazyBean
  public void setUnikennung(String unikennung) {
    this.unikennung = unikennung;
  }

  @LazyBean
  public void setInteressen(ArrayList<String> interessen) {
    this.interessen = interessen;
  }
}
