#sistema de gestión de ventas
def calcular_subTtal(precio, cantidad):
    return precio * cantidad

def calcular_descuento(subtotal):
    if subtotal >= 100000:
        return subtotal * 0.15
    elif subtotal >= 50000 and subtotal < 100000:
        return subtotal * 0.10
    else:
        return 0

def calcular_iva(monto):
    return monto * 0.19

def calcular_total(subtotal, descuento, iva):
    return subtotal - descuento + iva

def mostrar_resumen(producto, precio, cantidad, subtotal, descuento, iva, total):
    print("\n=== RESUMEN DE COMPRA ===")
    print(f"Producto: {producto}")
    print(f"Precio: {precio}")
    print(f"Cantidad: {cantidad}")
    print(f"Subtotal: ${subtotal}")
    print(f"Descuento: ${descuento}")
    print(f"Iva: {iva}")
    print(f"Total: ${total}")
    print("="*10)

#Variable para acumular ventas
ventas_acumuladas = 0

while True:
    print("\n===MENU===")
    print("1. Registrar ventas.")
    print("2. Mostrar total de ventas acumuladas.")
    print("3. Salir.")

    try:
        opcion = int(input("Ingrese la operación a realizar: (1-3)"))

        if opcion == 1:
            producto = input("Ingrese el nombre del producto: ")
            precio = float(input("Ingrese el precio unitario: "))
            cantidad = int(input("Ingrese cantidad: "))
            subtotal = calcular_subTtal(precio, cantidad)
            descuento = calcular_descuento(subtotal)
            #IVA calculado sobre el subtotal con descuento
            iva = calcular_iva(subtotal-descuento)
            total = calcular_total(subtotal, descuento, iva)

            ventas_acumuladas += total

            mostrar_resumen(producto, precio, cantidad, subtotal, descuento, iva, total)
        elif opcion == 2:
            print(f"Total de ventas acumuladas: {ventas_acumuladas}")
        elif opcion == 3:
            print("Saliendo del programa....")
            break
        else:
            print("Ingrese una opción valida")
    except ValueError:
        print("Error: Ingrese una opción correcta, debe ser (1-3).")
