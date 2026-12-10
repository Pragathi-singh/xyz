#include<iostream>
#include<string>
using namespace std;

//Unipolar NRZ
void unipolar(string bits){
    cout<<"\nUnipolar NRZ\n";
    cout<<"Bits: ";
    int n=bits.length();

    for(int i=0;i<n;i++){
        cout<<bits[i]<<" ";

    }

    cout<<"\n+V   :";

    for(int i=0;i<n;i++){
        if(bits[i] == '1'){
            cout<<"---- ";
        }
        else
            cout<<"    ";
    }

    cout<<"\n0V   : ";
    for(int i=0;i<n;i++){
        if(bits[i] == '0'){
            cout<<"---- ";
        
        }
        else
            cout<<"    ";
    }
    cout<<"\n";
}


//Polar-NRZ
void polar(string bits){
    cout<<"\nPolar NRZ-L\n";
    cout<<"Bits: ";

    int n=bits.length();

    for(int i=0;i<n;i++){
        cout<<bits[i]<<" ";

    }

    cout<<"\n+V :";
    for(int i=0;i<n;i++){
        if(bits[i] == '0'){
            cout<<"---- ";
        }
        else    
            cout<<"    ";
    }

    cout << "\n0V :";

    for (int i = 0; i < bits.length(); i++)
        cout << "-----";
        
    cout<<"\n-V :";
    for(int i=0;i<n;i++){
        if(bits[i] == '1'){
            cout<<"---- ";
        }
        else
            cout<<"    ";
    }
    cout<<"\n";
}



int main()
{
    string bits;

    cout << "Enter binary data: ";
    cin >> bits;

    unipolar(bits);
    polar(bits);

    return 0;
}