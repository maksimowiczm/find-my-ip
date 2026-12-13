{
  description = "Food you development environment";

  inputs = {
    nixpkgs.url = "github:nixos/nixpkgs?ref=nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs =
    { nixpkgs, flake-utils, ... }:
    flake-utils.lib.eachSystem [ "x86_64-linux" "aarch64-darwin" ] (
      system:
      let
        pkgs = nixpkgs.legacyPackages.${system};
      in
      {
        devShells.default = pkgs.mkShell {
          packages = with pkgs; [
            just
            temurin-bin-25
            nixfmt
            zensical
          ];

          KTFMT_JAR = pkgs.fetchurl {
            url = "https://github.com/Kotlin/ktfmt/releases/download/v0.65/ktfmt-0.65-with-dependencies.jar";
            sha256 = "aba9753b6ab387926179ab7318ba8e0c33dad483ebc72f633e79522265b15214";
          };

          shellHook = "just | ${pkgs.lolcat}/bin/lolcat";
        };
      }
    );
}
