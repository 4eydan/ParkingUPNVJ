import com.example.parkingupnvj.VehicleQr
fun main() {
 check(VehicleQr.parse("PARKINGUPNVJ|1|CAR|B 1234 UPN") == VehicleQr("Car", "B 1234 UPN"))
 check(VehicleQr.parse("PARKINGUPNVJ|1|MOTORCYCLE|b5678upn") == VehicleQr("Motorcycle", "B 5678 UPN"))
 for (bad in listOf("https://example.com", "PARKINGUPNVJ|2|CAR|B 1234 UPN", "PARKINGUPNVJ|1|TRUCK|B 1234 UPN", "PARKINGUPNVJ|1|CAR|", "PARKINGUPNVJ|1|CAR|B 12345 UPN", "PARKINGUPNVJ|1|CAR|B 1234 UPN|extra")) check(VehicleQr.parse(bad)==null)
 check(VehicleQr.normalizePlate("  b  1234 upn ")=="B 1234 UPN")
 check(VehicleQr.normalizePlate("1234")==null)
 println("10 checks passed")
}
