#!/bin/bash

NAME_PROYECT=$1
NAME_DIRECTORY=$2
MAME_CLASS=$3
MAME_CLASS_LOWERCASE="${MAME_CLASS,,}"

if [ -z $NAME_PROYECT ]; then
	echo "No NAME_PROYECT configuration ... exit!"
	exit 1
fi

if [ -z NAME_DIRECTORY ]; then
	echo "No NAME_DIRECTORY configuration ... exit!"
	exit 1
fi

PATH_ORIGINAL=$PWD

cd ..
# 1. Use a unique variable name (not PATH)
MY_PATH="$PWD/$NAME_PROYECT/src/main/java/$NAME_DIRECTORY"
echo "create in directory $MY_PATH"

## 2. Move to that directory
#cd "$MY_PATH"

# 3. Create the config folder inside it
mkdir -p "$MY_PATH/config"
mkdir -p "$MY_PATH/controller"
mkdir -p "$MY_PATH/dto"
mkdir -p "$MY_PATH/exception"
mkdir -p "$MY_PATH/mapper"
mkdir -p "$MY_PATH/model"
mkdir -p "$MY_PATH/repository"
mkdir -p "$MY_PATH/service/impl"


cd "$MY_PATH/controller"
# Creo las clases de Controller
cat << EOF > "${MAME_CLASS}Controller.java"
package ${NAME_DIRECTORY}.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/${MAME_CLASS_LOWERCASE}") // Igualamos el versionado v1
@RequiredArgsConstructor
public class ${MAME_CLASS}Controller {

}
EOF


cd "$MY_PATH/dto"
# 3. Creo las clases de dto
cat << EOF > "${MAME_CLASS}Request.java"
package ${NAME_DIRECTORY}.dto;

public class ${MAME_CLASS}Request {

}
EOF

cat << EOF > "${MAME_CLASS}Response.java"
package ${NAME_DIRECTORY}.dto;

public class ${MAME_CLASS}Response {

}
EOF



# Muevo las clases de exception
cp -r "$PATH_ORIGINAL/exception" "$MY_PATH/"


sed -i "s|package service\.exception;|package ${NAME_DIRECTORY}.exception;|g" "${MY_PATH}/exception/GlobalControllerAdvice.java"

sed -i "s|package service\.exception;|package ${NAME_DIRECTORY}.exception;|g" "${MY_PATH}/exception/ResourceNotFoundException.java"

cd "$MY_PATH/mapper"
# Creo las clases mapper
cat << EOF > "${MAME_CLASS}Mapper.java"
package ${NAME_DIRECTORY}.mapper;

@Mapper(componentModel = "spring")
public interface ${MAME_CLASS}Mapper {

}
EOF

cd "$MY_PATH/model"
# Creo las clases model
cat << EOF > "${MAME_CLASS}.java"
package ${NAME_DIRECTORY}.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "t_${MAME_CLASS_LOWERCASE}")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ${MAME_CLASS} {

}
EOF

cd "$MY_PATH/repository"
# Creo las clases mapper
cat << EOF > "${MAME_CLASS}Repository.java"
package ${NAME_DIRECTORY}.repository;
public interface ${MAME_CLASS}Repository {

}
EOF

cd "$MY_PATH/service/impl"
# Creo las clases mapper
cat << EOF > "${MAME_CLASS}ServiceImpl.java"
package ${NAME_DIRECTORY}.service.impl;


import ${NAME_DIRECTORY}.dto.OrderRequest;
import ${NAME_DIRECTORY}.dto.OrderResponse;
import ${NAME_DIRECTORY}.service.OrderService;

import java.util.List;

public class ${MAME_CLASS}ServiceImpl  implements ${MAME_CLASS}Service {

}
EOF


cd "$MY_PATH/service"
# Creo las clases mapper
cat << EOF > "${MAME_CLASS}Service.java"
package ${NAME_DIRECTORY}.service;

import ${NAME_DIRECTORY}.dto.OrderRequest;
import ${NAME_DIRECTORY}.dto.OrderResponse;
import ${NAME_DIRECTORY}.service.OrderService;

import java.util.List;

@Service
public interface ${MAME_CLASS}Service {
    ${MAME_CLASS}Response create${MAME_CLASS}(${MAME_CLASS}Request ${MAME_CLASS_LOWERCASE}Request);
    List<${MAME_CLASS}Response> getAll${MAME_CLASS}();
    ${MAME_CLASS}Response update${MAME_CLASS}(Long id, ${MAME_CLASS}Request ${MAME_CLASS_LOWERCASE}Request);
    void delete${MAME_CLASS}(Long id);
}
EOF





