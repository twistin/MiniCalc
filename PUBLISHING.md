# Publishing MiniCalc

## 1. Create the remote repository

Create a public repository, ideally named `MiniCalc`.

## 2. Push this local folder

```bash
git remote add origin git@github.com:YOUR_USER/MiniCalc.git
git add .
git commit -m "Initial release"
git push -u origin main
```

## 3. Tag the first release

```bash
git tag 0.1.0
git push origin 0.1.0
```

## 4. Add it to the community Quarks directory

Open a pull request against:

- <https://github.com/supercollider-quarks/quarks>

Add this line to `directory.txt`:

```text
MiniCalc=https://github.com/YOUR_USER/MiniCalc@tags/0.1.0
```

## 5. Optional install commands for users

Before the directory PR is merged:

```supercollider
Quarks.install("https://github.com/YOUR_USER/MiniCalc");
```

After it is merged in the community directory:

```supercollider
Quarks.install("MiniCalc");
```
