┌─────────────────────────────────────────────────────────────┐
│  BETREUER (Aggregate Root)                                  │
├─────────────────────────────────────────────────────────────┤
│  - SupervisorID (Value Object)                              │
│  - Name (Value Object)                                      │
│  - ContactInfo (Value Object:  Email, Office, etc.)         │
│  - Set<Tag> tags (Value Objects)                            │
│  - List<ProfileDocument> documents (Entities)               │
│  - List<ProfileLink> links (Value Objects)                  │
│  - List<ThesisTopic> topics (Entities)                      │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  STUDENT (Aggregate Root)                                   │
├─────────────────────────────────────────────────────────────┤
│  - StudentID (Value Object)                                 │
│  - Name (Value Object)                                      │
│  - Set<CompletedCourse> completedCourses (Value Objects)    │
│  - Set<Tag> interests (Value Objects)                       │
└─────────────────────────────────────────────────────────────┘
