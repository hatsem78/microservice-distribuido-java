#!/bin/bash

# 1. Crear la cabecera limpia (sin usar echo -e para evitar el -e)
printf "#!/bin/bash\n\n" > export.sh

# 2. Procesar el Dockerfile línea por línea de forma nativa
sed -e :a -e '/\\$/N; s/\\\n//; ta' Dockerfile | grep -E '^ENV' | sed 's/^ENV //' | tr ' ' '\n' | sed 's/\r//g' | grep -v '^$' | while IFS='=' read -r clave valor; do
    # Escribir los exports en el archivo
    echo "export ${clave}=${valor};" >> export.sh
done

# 3. Escribir el inicio del comando echo con una barra simple
printf "\necho \\\\\n" >> export.sh

# 4. Generar las líneas del echo dinámico de forma nativa
sed -e :a -e '/\\$/N; s/\\\n//; ta' Dockerfile | grep -E '^ENV' | sed 's/^ENV //' | tr ' ' '\n' | sed 's/\r//g' | grep -v '^$' | while IFS='=' read -r clave valor; do
    # Escribir cada variable con su formato exacto y una barra simple
    echo "${clave}=\$${clave}\";\" \\" >> export.sh
done

# 5. Eliminar de forma segura la barra simple sobrante de la última línea
sed -i '$ s/ \\$//' export.sh

# 6. Asignar permisos de ejecución
chmod +x export.sh
