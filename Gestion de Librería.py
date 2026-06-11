while True:
    print("\n===LIBRERÍA===")
    print("1. Registrar Libro.")
    print("2. Buscar Libro.")
    print("3. Actualizar Stock.")
    print("4. Mostrar Inventario.")
    print("5. Mostrar Libro más caro.")
    print("6. Eliminar Libro.")
    print("7. Salir.")

    try:
        opcion = int(input("Ingrese una opción: "))
        if opcion == 1:
            print()
        elif opcion == 2:
            print()
        elif opcion == 3:
            print()
        elif opcion == 4:
            print()
        elif opcion == 5:
            print()
        elif opcion == 6:
            print()
        elif opcion == 7:
            print("Saliendo de la librería....")
            break
        else:
            print("Ingrese una opción valida (1-7).")
    except ValueError:
        print("Error: Ingrese una opción valida")