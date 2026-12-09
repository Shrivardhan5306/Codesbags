#include <iostream>
#include <string>
using namespace std;

int main() {
    string binary, top, mid, bottom;
    int choice;

    do {
        cout << "\n===== LINE CODING TECHNIQUES =====";
        cout << "\n1. Unipolar NRZ";
        cout << "\n2. Polar NRZ-L";
        cout << "\n3. Polar NRZ-I";
        cout << "\n4. Bipolar AMI";
        cout << "\n5. Manchester Encoding";
        cout << "\n6. Differential Manchester";
        cout << "\n7. Exit";
        cout << "\nEnter your choice: ";
        cin >> choice;

        if (choice == 7) {
            cout << "\nExiting Program...";
            break;
        }

        if (choice < 1 || choice > 7) {
            cout << "\nInvalid Choice!!!\n";
            continue;
        }

        cout << "Enter Binary Number: ";
        cin >> binary;

        bool valid = true;
        for (char bit : binary) {
            if (bit != '0' && bit != '1') {
                valid = false;
                break;
            }
        }

        if (!valid) {
            cout << "Invalid Input!!!\n";
            continue;
        }

        top = mid = bottom = "";

        switch (choice) {
            case 1:
                for (char bit : binary) {
                    if (bit == '1') {
                        top += "-----|";
                        mid += "     |";
                        bottom += "     ";
                    } else {
                        top += "     |";
                        mid += "     |";
                        bottom += "-----|";
                    }
                }
                cout << "\nUnipolar NRZ Encoding Scheme:\n\n";
                break;

            case 2:
                for (char bit : binary) {
                    if (bit == '1') {
                        top += "     |";
                        mid += "     |";
                        bottom += "-----|";
                    } else {
                        top += "-----|";
                        mid += "     |";
                        bottom += "     ";
                    }
                }
                cout << "\nPolar NRZ-L Encoding Scheme:\n\n";
                break;

            case 3: {
                int level = -1;
                for (char bit : binary) {
                    if (bit == '1')
                        level *= -1;

                    if (level == 1) {
                        top += "-----|";
                        mid += "     |";
                        bottom += "     |";
                    } else {
                        top += "     |";
                        mid += "     |";
                        bottom += "-----|";
                    }
                }
                cout << "\nPolar NRZ-I Encoding Scheme:\n\n";
                break;
            }

            case 4: {
                int lastLevel = -1;
                for (char bit : binary) {
                    int level;

                    if (bit == '0')
                        level = 0;
                    else {
                        lastLevel *= -1;
                        level = lastLevel;
                    }

                    if (level == 1) {
                        top += "-----|";
                        mid += "     |";
                        bottom += "     |";
                    } else if (level == 0) {
                        top += "     |";
                        mid += "-----|";
                        bottom += "     |";
                    } else {
                        top += "     |";
                        mid += "     |";
                        bottom += "-----|";
                    }
                }
                cout << "\nBipolar AMI Encoding Scheme:\n\n";
                break;
            }

            case 5:
                for (char bit : binary) {
                    if (bit == '0') {
                        top += "-----|     |";
                        mid += "     |     |";
                        bottom += "     |_____|";
                    } else {
                        top += "     |-----|";
                        mid += "     |     |";
                        bottom += "_____|     |";
                    }
                }
                cout << "\nManchester Encoding Scheme:\n\n";
                break;

            case 6: {
                int level = 1;
                for (char bit : binary) {
                    if (bit == '0')
                        level *= -1;

                    if (level == 1) {
                        top += "-----|";
                        mid += "     |";
                        bottom += "     |";
                    } else {
                        top += "     |";
                        mid += "     |";
                        bottom += "-----|";
                    }

                    level *= -1;

                    if (level == 1) {
                        top += "-----|";
                        mid += "     |";
                        bottom += "     |";
                    } else {
                        top += "     |";
                        mid += "     |";
                        bottom += "-----|";
                    }
                }
                cout << "\nDifferential Manchester Encoding Scheme:\n\n";
                break;
            }
        }

        cout << top << endl;
        cout << mid << endl;
        cout << bottom << endl;

    } while (true);

    return 0;
}
