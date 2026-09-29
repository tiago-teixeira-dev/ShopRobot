# Repository of the Integrative Project of the 3th Semester of LEI

[Project Management](./management/README.md)

[Technical Documentaion of the Project](./doc/readme.md)

## General Instructions

This is a template of the structure of the repository you should use.

Students should follow the struture of the template but the actual contents are only for illustration.

Please consider the following instructions.

You may remove this section after reading and applying its guidelines.

### Folders and Files

#### Doc

Ihis is the folder that should contain the technical documentation of the project

Inside there is a **domain-model** folder that contains the domain model in PlantUML.

There is also a **glossary** folder where you should put the glossary of the project.

Each User Story should have a sub folder for its technical documentation. There is an example in the folder **doc/USLP01**.

#### Application Folders

The code for each application of the project should reside in a specific folder. In this template you will find a **JavaApp** folder that includes three example java application and one shared library, and uses maven, a H2 database and the DAO pattern.

#### Lib

This folders contains the PlantUML jar file that is used to generate the PlantUML **svg** output files.

#### .gitignore

Please keep the **.gitignore** file updated so that no garbage is added to the repository!

### IMPORTANT

As far as possible all diagrams should be produced in PlantUML. Their source code should reside in **puml** files and the graphical output in **svg** files.

You can use the **generate-diagrams.sh** script to generate the **svg** files for all **puml** files inside the **doc** folder.

Do not forget to generate the **svg** files after changes to **puml** files.
