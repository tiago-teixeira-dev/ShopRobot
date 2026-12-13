# Technical Documentation for Team 2DH04

## Glossary

[Glossary](./glossary/readme.md)

NOTE: The glossary should be in synchronization with the domain model at all times!

## Domain Model

NOTE: the domain model should:
- include only concepts of the business;
- include entities an their attributes;
- all entities sould have an identity attribute from the business domain;
- "complex" attributes should be modeled as classes ("value objects");
- include direction in the associations;
- include business meaninfull names for associations;
- include multiplicities in the associations;
- include enumerates if necessary;
- you may also include meaninfull methods realated to the business.

**Domain Model Diagram**

![Domain Model](./domain-model/domain-model.svg)

## Assigned Work

Please keep this table updated at all times!

### 🏃 Sprint 1 Work Summary

USBD02 is the same deliverable as USLP02, and USBD03 the same as USLP01, so they link to those folders.

**DEV**
| Team Member | LAPR3 | BDDAD | ESINF | ARQCP | FSIAP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Carlos Pires** | [USLP01](./USLP01/readme.md) | [USBD03](./USLP01/readme.md), [USBD04](./USBD04/readme.md), [USBD05](./USBD05/readme.md) | [USEI03](./USEI03/readme.md) | — | — |
| **Gonçalo Leite** | [USLP03](./USLP03/readme.md) | [USBD01](./USBD01/readme.md) | [USEI01](./USEI01/readme.md) | — | — |
| **João Teixeira** | [USLP02](./USLP02/readme.md) | [USBD02](./USLP02/readme.md) | [USEI04](./USEI04/readme.md), [USEI05](./USEI05/readme.md) | — | — |
| **Tiago Teixeira** | [USLP04](./USLP04/readme.md), [USLP05](./USLP05/readme.md), [USLP06](./USLP06/readme.md) | — | [USEI02](./USEI02/readme.md) | — | — |

**QA**

| Team Member | LAPR3 | BDDAD | ESINF | ARQCP | FSIAP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Carlos Pires** | [USLP04](./USLP04/qa-readme.md), [USLP05](./USLP05/qa-readme.md), [USLP06](./USLP06/qa-readme.md) | — | [USEI02](./USEI02/qa-readme.md) | — | — |
| **Gonçalo Leite** | — | — | [USEI03](./USEI03/qa-readme.md), [USEI04](./USEI04/qa-readme.md), [USEI05](./USEI05/qa-readme.md) | — | — |
| **João Teixeira** | [USLP01](./USLP01/qa-readme.md), [USLP03](./USLP03/qa-readme.md) | [USBD03](./USLP01/qa-readme.md) | — | — | — |
| **Tiago Teixeira** | [USLP02](./USLP02/qa-readme.md) | [USBD01](./USBD01/qa-readme.md), [USBD02](./USLP02/qa-readme.md), [USBD04](./USBD04/qa-readme.md), [USBD05](./USBD05/qa-readme.md) | [USEI01](./USEI01/qa-readme.md) | — | — |

### 🏃 Sprint 2 Work Summary

NFR06 to NFR11 are the BDDAD work of Sprint 2 (the requirements are in [USBD01](./USBD01/requirements.md)). NFR12 is the ARQCP work; its setup (#201) is shared by João and Carlos. Carry-over from Sprint 1: João did the back-office menu options of USEI03, USEI04 and USEI05 (#247) and the fix of the USLP04 duplicated shops (#248).

**DEV**
| Team Member | LAPR3 | BDDAD | ESINF | ARQCP | FSIAP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Carlos Pires** | [USLP08](./USLP08/readme.md), [USLP11](./USLP11/readme.md) | [NFR06](./NFR06/readme.md), [NFR07](./USBD01/requirements.md), [NFR08](./NFR08/readme.md) | [USEI08](./USEI08/readme.md) | [NFR12 setup](./NFR12/readme.md), [NFR12 AC05, AC06, AC08](./NFR12/readme.md) | — |
| **Gonçalo Leite** | [USLP07](./USLP07/readme.md), [USLP09](./USLP09/readme.md) | — | [USEI06](./USEI06/readme.md) | [NFR12 AC03, AC04, AC07](./NFR12/readme.md) | — |
| **João Teixeira** | [USLP12](./USLP12/readme.md), [USLP04 fix](./USLP04/readme.md) | [NFR06](./NFR06/readme.md) | [USEI09](./USEI09/readme.md), [USEI03](./USEI03/readme.md), [USEI04](./USEI04/readme.md), [USEI05](./USEI05/readme.md) (menu options) | [NFR12 setup](./NFR12/readme.md), [NFR12 AC09, AC10, AC11](./NFR12/readme.md) | — |
| **Tiago Teixeira** | [USLP10](./USLP10/readme.md) | [NFR08](./NFR08/readme.md) | [USEI07](./USEI07/readme.md), [USEI10](./USEI10/readme.md) | [NFR12 AC01, AC02, AC12](./NFR12/readme.md) | — |

**QA**

| Team Member | LAPR3 | BDDAD | ESINF | ARQCP | FSIAP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Carlos Pires** | [USLP09](./USLP09/qa-readme.md), [USLP12](./USLP12/qa-readme.md) | — | [USEI09](./USEI09/qa-readme.md) | [NFR12 AC01, AC02, AC12](./NFR12/qa-readme.md), [NFR12 AC09, AC10, AC11](./NFR12/qa-readme.md) | — |
| **Gonçalo Leite** | [USLP08](./USLP08/qa-readme.md), [USLP10](./USLP10/qa-readme.md) | [NFR07](./NFR07/qa-readme.md) | [USEI07](./USEI07/qa-readme.md) | [NFR12 setup](./NFR12/qa-readme.md) | — |
| **João Teixeira** | [USLP11](./USLP11/qa-readme.md) | [NFR08](./NFR08/qa-readme.md) | [USEI08](./USEI08/qa-readme.md), [USEI10](./USEI10/qa-readme.md) | [NFR12 AC05, AC06, AC08](./NFR12/qa-readme.md) | — |
| **Tiago Teixeira** | [USLP07](./USLP07/qa-readme.md) | [NFR06](./NFR06/qa-readme.md) | [USEI06](./USEI06/qa-readme.md) | [NFR12 AC03, AC04, AC07](./NFR12/qa-readme.md) | — |

### 🏃 Sprint 3 Work Summary

Each team member fills in their own row as their stories are done.

**DEV**
| Team Member | LAPR3 | BDDAD | ESINF | ARQCP | FSIAP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Carlos Pires** | [USLP16](./USLP16/readme.md) | | [USEI14](./USEI14/readme.md), [USEI16](./USEI16/readme.md) | [USAC02](./USAC02/readme.md), [USAC04](./USAC04/readme.md) | |
| **Gonçalo Leite** | [USLP14](./USLP14/readme.md) | | [USEI12](./USEI12/readme.md), [USEI13](./USEI13/readme.md) | [USAC01](./USAC01/readme.md), [USAC06](./USAC06/readme.md), [USAC07](./USAC07/readme.md) | |
| **João Teixeira** | [USLP15](./USLP15/readme.md) | | [USEI11](./USEI11/readme.md) | [USAC03](./USAC03/readme.md), [USAC05](./USAC05/readme.md), [USAC08](./USAC08/readme.md), [USAC10](./USAC10/readme.md) | |
| **Tiago Teixeira** | [USLP13](./USLP13/readme.md), [USLP17](./USLP17/readme.md), [USLP18](./USLP18/readme.md) | | [USEI15](./USEI15/readme.md) | [USAC09](./USAC09/readme.md) | |

**QA**

| Team Member | LAPR3 | BDDAD | ESINF | ARQCP | FSIAP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Carlos Pires** | [USLP15](./USLP15/qa-readme.md), [USLP17](./USLP17/qa-readme.md) | | [USEI15](./USEI15/qa-readme.md) | [USAC01](./USAC01/qa-readme.md), [USAC10](./USAC10/qa-readme.md) | |
| **Gonçalo Leite** | [USLP18](./USLP18/qa-readme.md) | | [USEI11](./USEI11/qa-readme.md), [USEI14](./USEI14/qa-readme.md), [USEI16](./USEI16/qa-readme.md) | [USAC02](./USAC02/qa-readme.md), [USAC05](./USAC05/qa-readme.md) | |
| **João Teixeira** | [USLP13](./USLP13/qa-readme.md), [USLP16](./USLP16/qa-readme.md) | | [USEI12](./USEI12/qa-readme.md) | [USAC04](./USAC04/qa-readme.md), [USAC07](./USAC07/qa-readme.md), [USAC09](./USAC09/qa-readme.md) | |
| **Tiago Teixeira** | [USLP14](./USLP14/qa-readme.md) | | [USEI13](./USEI13/qa-readme.md) | [USAC03](./USAC03/qa-readme.md), [USAC06](./USAC06/qa-readme.md), [USAC08](./USAC08/qa-readme.md) | |

## Generative AI Usage

[AI usage log](./ai-usage-log.md) (project statement §3.6).
