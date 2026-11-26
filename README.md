# Van Gogh Art Gallery Management

A Java Swing desktop app for a Van Gogh art gallery. Visitors sign up, browse the gallery and buy from the gallery shop. An admin manages the artworks and the shop products.

![Start screen](screenshots/home.png)

## Live demo

**Try it in your browser:** https://protitiprachi.github.io/ArtGalleryManagement/

The original Java Swing app runs in the browser through [CheerpJ](https://cheerpj.com/), with no install. The first load takes 10–20 seconds. Your accounts and orders are saved only in your own browser.

To rebuild the demo after changing the code, run `build-web.bat` (or `build-web.sh`). It writes `docs/app.jar`; `docs/index.html` is the page GitHub Pages serves.

## Screenshots

| Gallery | Artwork details |
|---|---|
| ![Gallery](screenshots/gallery.png) | ![Artwork details](screenshots/artwork.png) |
| **Shop** | **Product details** |
| ![Shop](screenshots/shop.png) | ![Product details](screenshots/product.png) |
| **Sign up** | **Admin dashboard** |
| ![Sign up](screenshots/signup.png) | ![Admin dashboard](screenshots/admin.png) |

## Requirements

- JDK 8 or newer (`javac` and `java` on the PATH)
- Windows for the `.bat` scripts. On other systems, use the commands under "Build by hand".

## Build and run

From the project folder:

```bat
build.bat
run.bat
```

`build.bat` compiles everything into `out\`. `run.bat` builds first if needed, then starts the app.

### Build by hand

```bat
mkdir out
javac -encoding UTF-8 -d out Start.java Admin\*.java ArtGallery\*.java LoginInterface\*.java Shop\*.java User\*.java
java -cp out Start
```

Always pass `-encoding UTF-8`, or the taka sign (৳) in prices will show as garbled text.
Run the app from the project folder, because it loads pictures from `ArtGallery\` and `Shop\` and writes its data files there.

## First run

1. Click **ADMIN** on the start screen.
2. No admin account exists yet, so the screen says **Create Admin Account**. Enter an admin ID and a password (at least 6 characters), then confirm the password.
3. The account is saved in `admin.txt` (password hashed). From then on, this screen is a normal login.

Users create their own accounts with **USER > Sign Up**.

## Features

**Users**
- Sign up with name, email, gender, date of birth, password and a security question. Email and date of birth are checked.
- Log in, or reset a forgotten password by answering the security question.
- Browse the gallery and open any artwork for its picture and description.
- Shop in three sections (Prints, Decor, Fashion), add items to a cart, remove items and check out. Orders are saved in `orders.txt`.
- **Logout** (in the gallery) empties the cart and clears the login form.

**Admin**: see [ADMIN_GUIDE.md](ADMIN_GUIDE.md).
- Create, edit, delete, hide and show artworks.
- Create, edit, delete, hide and show shop products, including picture, price, section and details.
- Preview the gallery and shop as a visitor sees them.

## Data files

The app creates these files in the project folder when needed. All of them are plain text and listed in `.gitignore`.

| File | Contents |
|------|----------|
| `data.txt` | User accounts: one line each. Passwords and security answers are stored as salted PBKDF2 hashes. |
| `admin.txt` | The admin ID and password hash. Delete it to set up a new admin account on the next start. |
| `gallery.txt` | Artwork catalog. Created on the first admin change. Until then the 8 built-in artworks are used. |
| `shop.txt` | Product catalog. Created on the first admin change. Until then the 17 built-in products are used. |
| `orders.txt` | One line per checkout: time, user, items, total. |
| `ArtGallery/uploads/`, `Shop/uploads/` | Pictures the admin added. |

`gallery_state.txt` and `shop_state.txt` come from the old version, which only stored show/hide flags. They are read once to keep those settings, then replaced by `gallery.txt` and `shop.txt`.

## Project structure

```
Start.java                 entry point, opens the start screen
LoginInterface/Login       start screen (Admin / User / Close)
Admin/
  AdminLogin               admin login, or first-run admin setup
  AdminAccount             reads and writes admin.txt
  AdminDashboard           CRUD screen for artworks and products
  ArtworkEditor            add / edit artwork form
  ProductEditor            add / edit product form
  ImagePicker              "Browse..." picture field used by both forms
ArtGallery/
  Artwork                  one artwork (data)
  GalleryStorage           artwork catalog plus shared file and picture helpers
  ArtTem                   gallery grid
  ArtworkDetail            detail page for one artwork
Shop/
  Product                  one product (data)
  ShopStorage              product catalog, cart and orders
  ShopFrame                shop grid with Prints / Decor / Fashion sections
  ProductDetail            detail page for one product
User/
  Account                  reads and writes data.txt
  PasswordHasher           salted PBKDF2 password hashing
  UserLogin                user login and forgot password
  UserSignUp               sign-up form
```

## Security notes

- There is no default or built-in admin password.
- **Ctrl+Shift+A** on the start screen, the user login or the admin login opens the admin dashboard directly, **without a password**. Anyone using the PC can do this, so keep that in mind before letting others use it. To turn the shortcut off, remove the three `registerAdminShortcut(...)` calls in `Login.java`, `UserLogin.java` and `AdminLogin.java`.
- Passwords and security answers are never stored in readable form. Accounts saved in plain text by the old version still work: the first login converts them to hashes.
- Anyone who can edit files in the project folder can delete `admin.txt` and create a new admin. That is fine for a desktop app on your own PC. Do not use this design on a shared server.

## Known limitations

- Checkout records the order but does not take payment and does not track stock.
- Windows have a fixed size (1090 x 750) and do not resize well.
- The "Dekko" title font is not installed on most PCs, so Java uses a default font instead.
- In the built-in data, both schoolbags show the postcard measurements (18 x 12 cm, 446 g). The original code had them that way. The admin can correct them with **Edit**.

All changes made in this version are listed in [changes.html](changes.html).
