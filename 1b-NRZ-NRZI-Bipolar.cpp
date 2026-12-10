#include<iostream>
#include<string>
using namespace std;

void printbits(string bits){
    cout<<"Bits:";
    int n=bits.length();
    for(int i=0;i<n;i++){
        cout<<bits[i]<<" ";
    }
    cout<<"\n";
}

void NRZ(string bits){
    cout<<"\nNRZ (Polar NRZ L)\n";
    printbits(bits);
    int n=bits.length();

    cout<<"\n+V: ";
    for(int i=0;i<n;i++){
        if(bits[i]== '0')
            cout<<"---- ";
        else    
            cout<<"    ";
    }

    cout<<"\n0V: ";
    for(int i=0;i<n;i++){
        cout<<"-----";
    }

    cout<<"\n-V: ";
    for(int i=0;i<n;i++){
        if(bits[i]== '1'){
            cout<<"---- ";
        }
        else
            cout<<"    ";
    }

    cout<<"\n";
}

//NRZ Inverted
void NRZI(string bits){
    cout<<"\nNRZ Inverted\n";
    printbits(bits);
    int n=bits.length();

    int level=1;
    int signal[1000];

    for(int i=0;i<n;i++){
        if(bits[i]=='1'){
            level=-level;
        }
        signal[i]=level;
    }

    cout<<"+V: ";
    for (int i = 0; i < bits.length(); i++)
    {
        if (signal[i] == 1)
            cout << "----- ";
        else
            cout << "     ";
    }

    cout << "\n0V: ";
    for (int i = 0; i < bits.length(); i++)
        cout << "------";

    cout << "\n-V: ";
    for (int i = 0; i < bits.length(); i++)
    {
        if (signal[i] == -1)
            cout << "----- ";
        else
            cout << "     ";
    }
    cout << "\n";

}

// 3. Bipolar AMI
void bipolarAMI(string bits)
{
    cout << "\nBIPOLAR AMI\n";
    printbits(bits);

    int signal[1000];
    int level = 1;

    for (int i = 0; i < bits.length(); i++)
    {
        if (bits[i] == '0')
            signal[i] = 0;
        else
        {
            signal[i] = level;
            level = -level;
        }
    }

    cout << "+V: ";
    for (int i = 0; i < bits.length(); i++)
    {
        if (signal[i] == 1)
            cout << "----- ";
        else
            cout << "     ";
    }

    cout << "\n0V: ";
    for (int i = 0; i < bits.length(); i++)
    {
        if (signal[i] == 0)
            cout << "------";
        else
            cout << "     ";
    }

    cout << "\n-V: ";
    for (int i = 0; i < bits.length(); i++)
    {
        if (signal[i] == -1)
            cout << "----- ";
        else
            cout << "     ";
    }
    cout << "\n";
}

int main()
{
    string bits;

    cout << "Enter binary data: ";
    cin >> bits;


    NRZ(bits);
    NRZI(bits);
    bipolarAMI(bits);

    return 0;
}