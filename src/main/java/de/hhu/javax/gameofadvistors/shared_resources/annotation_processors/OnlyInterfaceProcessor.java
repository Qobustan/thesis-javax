package de.hhu.javax.gameofadvistors.shared_resources.annotation_processors;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;

@SupportedAnnotationTypes(
    "de.hhu.javax.gameofadvistors.main.java.shared_resources.annotations.AggregateMemberObjectInterface")
@SupportedSourceVersion(SourceVersion.RELEASE_25)
public class OnlyInterfaceProcessor extends AbstractProcessor {

  @Override
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    for (Element element :
        roundEnv.getElementsAnnotatedWith(AggregateMemberObjectInterface.class)) {
      if (element.getKind() != ElementKind.INTERFACE) {
        processingEnv
            .getMessager()
            .printMessage(
                Diagnostic.Kind.ERROR,
                "@OnlyInterface darf nur auf Interfaces verwendet werden!",
                element);
      }
    }
    return true;
  }
}
