{
  description = "NIX environment for SpringBoot Application (VibeOn)";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs = { self, nixpkgs }:
  let
    system = "x86_64-linux";
    pkgs = import nixpkgs { inherit system; };
  in {
    devShells.${system}.default = pkgs.mkShell {
      packages = with pkgs; [
        jdk17
        maven
      ];

      shellHook = ''
        echo "JavaFX dev shell"
        java --version
        mvn -v
      '';
    };
  };
}