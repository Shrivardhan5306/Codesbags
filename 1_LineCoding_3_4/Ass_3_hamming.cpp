#include <iostream>
#include <vector>
#include <string>
using namespace std;

// Check whether a position is a power of 2
bool p2(int n) {
    return n > 0 && (n & (n - 1)) == 0;
}

int main() {
    string data, received;
    int r = 0;

    cout << "Enter Data Bits (7 or 8 bits): ";
    cin >> data;

    int m = data.length();

    if (m != 7 && m != 8) {
        cout << "Enter exactly 7 or 8 data bits!" << endl;
        return 0;
    }

    for (char bit : data) {
        if (bit != '0' && bit != '1') {
            cout << "Invalid data! Enter binary bits only." << endl;
            return 0;
        }
    }

    // Calculate redundancy bits
    while ((1 << r) < m + r + 1) {
        r++;
    }

    int n = m + r;
    vector<int> h(n + 1, 0);

    // Place data bits in non-parity positions
    for (int i = 0, p = 1; p <= n; p++) {
        if (!p2(p)) {
            h[p] = data[i++] - '0';
        }
    }

    // Calculate even parity bits
    for (int p = 1; p <= n; p *= 2) {
        int parity = 0;

        for (int i = 1; i <= n; i++) {
            if (i & p) {
                parity ^= h[i];
            }
        }

        h[p] = parity;
    }

    cout << "\nRedundancy Bits: " << r << endl;
    cout << "Hamming Code: ";

    for (int i = n; i >= 1; i--) {
        cout << h[i];
    }
    cout << endl;

    // Receive the complete codeword
    cout << "\nEnter Received Hamming Code (" << n
         << " bits): ";
    cin >> received;

    if ((int)received.length() != n) {
        cout << "Invalid code length!" << endl;
        return 0;
    }

    for (char bit : received) {
        if (bit != '0' && bit != '1') {
            cout << "Invalid received code!" << endl;
            return 0;
        }
    }

    // Store received bits using positions from right to left
    for (int i = n; i >= 1; i--) {
        h[i] = received[n - i] - '0';
    }

    // Calculate syndrome
    int error = 0;

    for (int p = 1; p <= n; p *= 2) {
        int parity = 0;

        for (int i = 1; i <= n; i++) {
            if (i & p) {
                parity ^= h[i];
            }
        }

        if (parity != 0) {
            error += p;
        }
    }

    // Detect and correct single-bit error
    if (error == 0) {
        cout << "\nNo Error Detected." << endl;
    }
    else if (error <= n) {
        cout << "\nError at Position: " << error << endl;

        h[error] ^= 1;

        cout << "Corrected Hamming Code: ";
        for (int i = n; i >= 1; i--) {
            cout << h[i];
        }
        cout << endl;
    }
    else {
        cout << "\nInvalid syndrome. Cannot correct reliably." << endl;
        return 0;
    }

    // Display corrected original data
    string correctedData = "";

    for (int i = n; i >= 1; i--) {
        if (!p2(i)) {
            correctedData += char('0' + h[i]);
        }
    }

    cout << "Corrected Data Bits: " << correctedData << endl;

    return 0;
}
