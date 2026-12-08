#include <iostream>
#include <string>
using namespace std;

bool isBinary(string s) {
    if (s.empty()) return false;
    for (char bit : s) {
        if (bit != '0' && bit != '1') return false;
    }
    return true;
}

// Function to perform modulo-2 division
string divideCRC(string data, string divisor) {
    string temp = data;
    for (int i = 0; i <= (int)temp.length() - (int)divisor.length(); i++) {
        if (temp[i] == '1') {
            for (int j = 0; j < (int)divisor.length(); j++) {
                temp[i + j] = (temp[i + j] == divisor[j]) ? '0' : '1';
            }
        }
    }
    return temp.substr(temp.length() - divisor.length() + 1);
}

int main() {
    string data, divisor;
    cout << "Enter data word: ";
    cin >> data;
    cout << "Enter divisor: ";
    cin >> divisor;

    // Validate data and divisor
    if (!isBinary(data) || !isBinary(divisor)) {
        cout << "Invalid input! Use binary digits only." << endl;
        return 0;
    }
    if (divisor.length() < 2 || divisor[0] != '1' || divisor.find('1') == string::npos) {
        cout << "Invalid divisor!" << endl;
        return 0;
    }

    // Append zeros to the data word
    string temp = data + string(divisor.length() - 1, '0');

    // Calculate CRC remainder
    string crc = divideCRC(temp, divisor);
    cout << "\nCRC Remainder: " << crc << endl;

    // Generate codeword
    string codeword = data + crc;
    cout << "Codeword: " << codeword << endl;

    // Receiver part
    string received;
    cout << "\nEnter transmitted/received codeword: ";
    cin >> received;

    if (!isBinary(received) || received.length() < divisor.length()) {
        cout << "Invalid received codeword!" << endl;
        return 0;
    }

    // Verify received codeword
    string remainder = divideCRC(received, divisor);
    cout << "Receiver CRC: " << remainder << endl;

    if (remainder.find('1') == string::npos) {
        cout << "NO ERROR DETECTED" << endl;
    } else {
        cout << "ERROR DETECTED" << endl;
    }

    return 0;
}
