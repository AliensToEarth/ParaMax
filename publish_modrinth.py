import argparse
import os
import subprocess


def main():
    parser = argparse.ArgumentParser(description="Publish ParaMax to Modrinth from one or more branches.")
    parser.add_argument("token", help="Modrinth API token")
    parser.add_argument("--branches", nargs="+", required=True,
                        help='Branches to publish, for example --branches "mc/26.2 mc/26.3"')
    parser.add_argument("--description", default="", help="Changelog text shown for the published version")
    parser.add_argument("--version", required=True, help='Mod version, for example --version "1.3.2"')
    args = parser.parse_args()

    branches = [name for item in args.branches for name in item.split()]
    environment = {**os.environ, "MODRINTH_TOKEN": args.token}
    start_branch = subprocess.run(["git", "branch", "--show-current"],
                                  capture_output=True, text=True, check=True).stdout.strip()

    properties = [f"-Pmod_version={args.version}"]
    if args.description:
        properties.append(f"-Pchangelog={args.description}")

    try:
        for branch in branches:
            print(f"publishing {args.version} from {branch}")
            subprocess.run(["git", "checkout", branch], check=True)
            subprocess.run(["./gradlew", "build", "modrinth", *properties],
                           check=True, env=environment)
    finally:
        subprocess.run(["git", "checkout", start_branch], check=True)


if __name__ == "__main__":
    main()
