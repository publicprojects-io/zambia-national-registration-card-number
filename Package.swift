// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "zambia-national-registration-card-number-with-swift",
    platforms: [.macOS(.v10_15), .iOS(.v13), .tvOS(.v13), .watchOS(.v6)],
    products: [
        .library(name: "PublicProjectsZambiaNationalRegistrationCardNumber", targets: ["PublicProjectsZambiaNationalRegistrationCardNumber"]),
    ],
    targets: [
        .target(name: "PublicProjectsZambiaNationalRegistrationCardNumber", path: "implementations/swift/Sources/PublicProjectsZambiaNationalRegistrationCardNumber"),
        .testTarget(name: "PublicProjectsZambiaNationalRegistrationCardNumberTests", dependencies: ["PublicProjectsZambiaNationalRegistrationCardNumber"], path: "implementations/swift/Tests/PublicProjectsZambiaNationalRegistrationCardNumberTests"),
    ]
)
