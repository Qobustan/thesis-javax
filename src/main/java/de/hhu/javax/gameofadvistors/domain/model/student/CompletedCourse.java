package de.hhu.javax.gameofadvistors.domain.model.student;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;

@AggregateMember
@AggregateMemberObjectInterface(forArchUnit = true)
public record CompletedCourse(String name) {}
