# Admin Guide

Log in with **ADMIN** on the start screen. On the very first run you create the admin account there (see the README).

Shortcut: press **Ctrl+Shift+A** on the start screen, the user login or the admin login to open the dashboard directly, without typing the password.

The dashboard has two parts: **Gallery Management** for artworks and **Shop Management** for products. Every change is saved to disk immediately.

## Artworks

Pick an artwork in the **Artwork** list. Hidden artworks are marked `[Hidden]`.

| Button | What it does |
|--------|--------------|
| **Add New** | Opens a form: title, year (optional), picture and description. The picture is copied into `ArtGallery/uploads/`. |
| **Edit** | Opens the same form filled in. Change any field. Pick a new picture only if you want to replace it. |
| **Delete** | Removes the artwork for good, after you confirm. |
| **Hide / Show** | Takes the artwork off display, or puts it back. Nothing is deleted. |
| **View Art** | Shows the gallery the way visitors see it. **Back** returns here. |

The 8 built-in artworks show their description as a picture. If you type a description in **Edit**, the typed text is shown instead. Clear the text to go back to the picture.

## Products

Choose a **Section** (Decor, Prints or Fashion), then pick a product in the **Product** list.

| Button | What it does |
|--------|--------------|
| **Add New** | Opens a form: section, name, price, picture and details. The new product goes into the section you pick in the form. |
| **Edit** | Change any field. Changing the section moves the product to that section. |
| **Delete** | Removes the product for good, after you confirm. |
| **Hide / Show** | Takes the product out of the shop, or puts it back. |
| **View Shop** | Shows the shop. **Back** returns here. |

Rules the forms check:
- Name or title must not be empty.
- Price must be a whole number from 1 to 10,000,000.
- Year, if given, must be a number such as `1889`.
- Pictures must be PNG, JPG or GIF.
- Product details: write one detail per line, for example `Weight : 155 grams`.

## Previewing

**View Art** and **View Shop** show the visitor pages. As the admin you can browse but not buy: the **CART** and **Add To Cart** buttons are hidden. In the gallery, **SHOP** opens the shop, and **Back** in the shop returns to the gallery.

## Logging out

**Logout** closes the dashboard and returns to the start screen.

## Resetting the admin password

Close the app, delete `admin.txt` in the project folder, and start the app again. The admin screen will ask you to create a new admin account.
